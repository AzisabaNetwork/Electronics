package net.azisaba.electronics.world;

import net.azisaba.electronics.world.block.EnergyStorage;
import net.azisaba.electronics.world.block.EnergyConsumer;
import net.azisaba.electronics.world.block.EnergyReceiver;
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
import java.util.function.IntUnaryOperator;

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
        if (!(data.getBlock() instanceof EnergyReceiver receiver)) return;

        var position = data.getBaseProperties();
        Circuit circuit = worlds.computeIfAbsent(world, Circuit::new);
        circuit.machines.put(new Position(position.x(), position.y(), position.z()), new Machine(world, region, data, receiver));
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
            return machine != null && machine.receiver.canInput(machine.data, face) ? machine : null;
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
        private final EnergyReceiver receiver;
        private final EnergyStorage storage;
        private final World world;
        private IntUnaryOperator energyInput;
        private int energy;
        private int inputLeft;
        private int outputLeft;

        private Machine(World world, RegionFile region, BaseElectronicsBlockData<?> data, EnergyReceiver receiver) {
            this.world = world;
            this.region = region;
            this.data = data;
            this.receiver = receiver;
            this.storage = receiver instanceof EnergyStorage battery ? battery : null;
            this.inputLeft = receiver.energyInputLimit(data);
            // Charge received during this transfer pass is available for output on the next tick.
            if (storage != null) {
                this.energy = Math.max(0, data.getDataOrDefault(storage.energyKey(), 0));
                this.outputLeft = Math.min(storage.energyOutputLimit(), energy);
            }
        }

        private void sendTo(Machine target) {
            int offered = Math.min(outputLeft, target.inputLeft);
            if (offered <= 0) return;
            int amount = target.receive(offered);
            if (amount <= 0) return;

            outputLeft -= amount;
            target.inputLeft -= amount;
            setEnergy(energy - amount);
        }

        private int receive(int offered) {
            if (receiver instanceof EnergyConsumer consumer) {
                if (energyInput == null) energyInput = consumer.createEnergyInput(world, region, data);
                return energyInput.applyAsInt(offered);
            }
            if (storage == null) return 0;
            int amount = Math.min(offered, storage.energyCapacity() - energy);
            if (amount > 0) setEnergy(energy + amount);
            return amount;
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
