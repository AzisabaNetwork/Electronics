package net.azisaba.electronics.world;

import net.azisaba.electronics.world.block.EnergyStorage;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class EnergyTransfer {
    private static final List<BlockFace> FACES = List.of(
            BlockFace.DOWN, BlockFace.UP, BlockFace.NORTH, BlockFace.SOUTH, BlockFace.WEST, BlockFace.EAST
    );
    private static final Set<Material> WIRES = Set.of(
            Material.IRON_BARS, Material.COPPER_BARS, Material.EXPOSED_COPPER_BARS,
            Material.WEATHERED_COPPER_BARS, Material.OXIDIZED_COPPER_BARS,
            Material.WAXED_COPPER_BARS, Material.WAXED_EXPOSED_COPPER_BARS,
            Material.WAXED_WEATHERED_COPPER_BARS, Material.WAXED_OXIDIZED_COPPER_BARS
    );

    private final Map<World, Circuit> worlds = new HashMap<>();

    public void add(World world, RegionFile region, BaseElectronicsBlockData<?> data) {
        if (!(data.getBlock() instanceof EnergyStorage storage)) return;

        var position = data.getBaseProperties();
        Circuit circuit = worlds.computeIfAbsent(world, Circuit::new);
        circuit.machines.put(new Position(position.x(), position.y(), position.z()), new Machine(region, data, storage));
    }

    public void transfer() {
        for (Circuit circuit : worlds.values()) {
            circuit.transfer();
        }
    }

    private static final class Circuit {
        private final World world;
        private final Map<Position, Machine> machines = new LinkedHashMap<>();
        private final Map<Position, Set<Machine>> cableReceivers = new HashMap<>();
        private final Map<Position, Boolean> cableBlocks = new HashMap<>();

        private Circuit(World world) {
            this.world = world;
        }

        private void transfer() {
            if (machines.size() < 2 || machines.values().stream().noneMatch(machine -> machine.inputLeft > 0)) return;
            for (var entry : machines.entrySet()) {
                Machine source = entry.getValue();
                if (source.outputLeft == 0) continue;

                Position position = entry.getKey();
                for (BlockFace face : FACES) {
                    if (!source.storage.canOutput(source.data, face)) continue;
                    Machine receiver = receiverAt(position.relative(face), face.getOppositeFace());
                    if (receiver != null) source.sendTo(receiver);
                }

                if (source.outputLeft == 0) continue;
                Set<Machine> wiredReceivers = new LinkedHashSet<>();
                for (BlockFace face : FACES) {
                    if (!source.storage.canOutput(source.data, face)) continue;
                    Position neighbor = position.relative(face);
                    if (isCable(neighbor)) {
                        wiredReceivers.addAll(receiversOnCable(neighbor));
                    }
                }
                for (Machine receiver : wiredReceivers) {
                    if (receiver != source) source.sendTo(receiver);
                    if (source.outputLeft == 0) break;
                }
            }
        }

        private Machine receiverAt(Position position, BlockFace face) {
            Machine machine = machines.get(position);
            return machine != null && machine.storage.canInput(machine.data, face) ? machine : null;
        }

        private Set<Machine> receiversOnCable(Position start) {
            Set<Machine> known = cableReceivers.get(start);
            if (known != null) return known;

            Set<Machine> receivers = new LinkedHashSet<>();
            Set<Position> visited = new HashSet<>();
            ArrayDeque<Position> pending = new ArrayDeque<>();
            visited.add(start);
            pending.add(start);

            while (!pending.isEmpty()) {
                Position position = pending.removeFirst();
                cableReceivers.put(position, receivers);
                for (BlockFace face : FACES) {
                    Position neighbor = position.relative(face);
                    Machine receiver = receiverAt(neighbor, face.getOppositeFace());
                    if (receiver != null) receivers.add(receiver);
                    if (isCable(neighbor) && visited.add(neighbor)) {
                        pending.addLast(neighbor);
                    }
                }
            }
            return receivers;
        }

        private boolean isCable(Position position) {
            return cableBlocks.computeIfAbsent(position, block ->
                    block.y() >= world.getMinHeight() && block.y() < world.getMaxHeight()
                            && world.isChunkLoaded(block.x() >> 4, block.z() >> 4)
                            && WIRES.contains(world.getBlockAt(block.x(), block.y(), block.z()).getType()));
        }
    }

    private static final class Machine {
        private final RegionFile region;
        private final BaseElectronicsBlockData<?> data;
        private final EnergyStorage storage;
        private int energy;
        private int inputLeft;
        private int outputLeft;

        private Machine(RegionFile region, BaseElectronicsBlockData<?> data, EnergyStorage storage) {
            this.region = region;
            this.data = data;
            this.storage = storage;
            this.energy = Math.max(0, data.getDataOrDefault(storage.energyKey(), 0));
            this.inputLeft = storage.energyInputLimit();
            // Charge received during this transfer pass is available for output on the next tick.
            this.outputLeft = Math.min(storage.energyOutputLimit(), energy);
        }

        private void sendTo(Machine target) {
            int room = target.storage.energyCapacity() - target.energy;
            int amount = Math.min(Math.min(outputLeft, target.inputLeft), room);
            if (amount <= 0) return;

            outputLeft -= amount;
            target.inputLeft -= amount;
            setEnergy(energy - amount);
            target.setEnergy(target.energy + amount);
        }

        private void setEnergy(int value) {
            energy = value;
            data.setData(storage.energyKey(), value);
            region.markDirty();
        }
    }

    private record Position(int x, int y, int z) {
        private Position relative(BlockFace face) {
            return new Position(x + face.getModX(), y + face.getModY(), z + face.getModZ());
        }
    }
}
