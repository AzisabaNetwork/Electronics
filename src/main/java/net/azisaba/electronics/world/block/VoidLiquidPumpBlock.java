package net.azisaba.electronics.world.block;

import net.azisaba.electronics.util.ItemStackUtils;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Axis;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Levelled;
import org.bukkit.block.data.Orientable;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntUnaryOperator;

/**
 * Liquid pump that removes liquid with energy
 */
public class VoidLiquidPumpBlock extends ElectronicsBlock implements EnergyConsumer {
    private static final BlockDisplay BLOCK_DISPLAY =
            BlockDisplay.simple(
                    ItemStackUtils.builder(Material.DRIED_KELP_BLOCK)
                            .itemModel(Key.key("electronics", "void_liquid_pump"))
                            .build());

    private static final int INPUT_ENERGY_PER_TICK = 250;
    private static final int BASE_ENERGY_PER_LIQUID = 5;
    private static final int MAX_HORIZONTAL_DISTANCE = 25;
    private static final int MAX_HOSE_LENGTH = 128;
    private static final List<BlockFace> HORIZONTAL_FACES = List.of(
            BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST
    );
    private static final Set<Material> HOSE = Set.of(
            Material.IRON_CHAIN, Material.COPPER_CHAIN, Material.EXPOSED_COPPER_CHAIN,
            Material.WEATHERED_COPPER_CHAIN, Material.OXIDIZED_COPPER_CHAIN,
            Material.WAXED_COPPER_CHAIN, Material.WAXED_EXPOSED_COPPER_CHAIN,
            Material.WAXED_WEATHERED_COPPER_CHAIN, Material.WAXED_OXIDIZED_COPPER_CHAIN
    );

    public VoidLiquidPumpBlock(@NotNull String name, @NotNull BlockProperties properties) {
        super(name, properties);
    }

    @Override
    public int energyInputLimit() {
        return INPUT_ENERGY_PER_TICK;
    }

    @Override
    public boolean canInput(BaseElectronicsBlockData<?> data, BlockFace face) {
        return face.isCartesian();
    }

    @Override
    public IntUnaryOperator createEnergyInput(World world, BaseElectronicsBlockData<?> data) {
        var position = data.getBaseProperties();
        int tip = findHoseTip(world, position.x(), position.y(), position.z());
        if (tip == position.y()) return offered -> 0;
        return new Intake(world, position.x(), position.z(), position.y() - 1, tip)::drain;
    }

    private static int findHoseTip(World world, int x, int y, int z) {
        int pumpY = y;
        int hoseLength = 0;
        while (y - 1 >= world.getMinHeight()) {
            Block below = world.getBlockAt(x, y - 1, z);
            if (!HOSE.contains(below.getType())
                    || !(below.getBlockData() instanceof Orientable chain) || chain.getAxis() != Axis.Y) {
                break;
            }
            if (hoseLength == MAX_HOSE_LENGTH) return pumpY;
            hoseLength++;
            y--;
        }
        return y;
    }

    private static ArrayDeque<Target> findTargets(World world, int x, int intakeY, int z, boolean atHose) {
        HorizontalPosition origin = new HorizontalPosition(x, z);
        Set<HorizontalPosition> visited = new HashSet<>();
        ArrayDeque<HorizontalPosition> pending = new ArrayDeque<>();
        List<Target> targets = new ArrayList<>();
        visited.add(origin);
        pending.add(origin);
        while (!pending.isEmpty()) {
            HorizontalPosition next = pending.removeFirst();
            int distance = Math.abs(next.x() - x) + Math.abs(next.z() - z);
            if (distance > MAX_HORIZONTAL_DISTANCE || !world.isChunkLoaded(next.x() >> 4, next.z() >> 4)) continue;

            Block block = world.getBlockAt(next.x(), intakeY, next.z());
            Material material = block.getType();
            if (material == Material.WATER || material == Material.LAVA) {
                if (isSource(block, material)) {
                    targets.add(new Target(block, material, BASE_ENERGY_PER_LIQUID + distance));
                }
            } else if (!material.isAir() && !(atHose && next.equals(origin))) {
                continue;
            }

            for (BlockFace face : HORIZONTAL_FACES) {
                HorizontalPosition neighbor = new HorizontalPosition(next.x() + face.getModX(), next.z() + face.getModZ());
                if (visited.add(neighbor)) pending.addLast(neighbor);
            }
        }
        targets.sort(Comparator.comparingInt(Target::cost));
        return new ArrayDeque<>(targets);
    }

    private static boolean isSource(Block block, Material liquid) {
        return block.getType() == liquid && block.getBlockData() instanceof Levelled level && level.getLevel() == 0;
    }

    private static final class Intake {
        private final World world;
        private final int x;
        private final int z;
        private final int tip;
        private final int bottom;
        private final int top;
        private final Map<Integer, ArrayDeque<Target>> layers = new HashMap<>();

        private Intake(World world, int x, int z, int top, int tip) {
            this.world = world;
            this.x = x;
            this.z = z;
            this.tip = tip;
            this.bottom = Math.max(world.getMinHeight(), tip - 1);
            this.top = top;
        }

        private int drain(int offered) {
            int used = 0;
            for (int y = top; y >= bottom && offered - used >= BASE_ENERGY_PER_LIQUID; y--) {
                ArrayDeque<Target> targets = layers.computeIfAbsent(y,
                        height -> findTargets(world, x, height, z, height >= tip));
                while (!targets.isEmpty()) {
                    Target target = targets.getFirst();
                    if (target.cost() > offered - used) break;
                    targets.removeFirst();
                    if (!isSource(target.block(), target.liquid())) continue;
                    target.block().setType(Material.AIR);
                    used += target.cost();
                }
            }
            return used;
        }
    }

    private record HorizontalPosition(int x, int z) {}

    private record Target(Block block, Material liquid, int cost) {}

    @Override
    public @NotNull BlockDisplay getBlockDisplay() {
        return BLOCK_DISPLAY;
    }

    @Override
    public @NotNull ItemStack defaultItemStack() {
        return ItemStackUtils.builder(Material.DRIED_KELP_BLOCK)
                .itemModel(Key.key("electronics", "void_liquid_pump"))
                .build();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.electronics.void_liquid_pump");
    }
}
