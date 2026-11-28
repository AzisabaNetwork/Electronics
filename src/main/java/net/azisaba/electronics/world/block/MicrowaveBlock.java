package net.azisaba.electronics.world.block;

import net.azisaba.electronics.AxisX;
import net.azisaba.electronics.util.ItemStackUtils;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.display.SimpleBlockDisplay;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.BlockFaceKey;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
import net.azisaba.electronics.world.item.ElectronicsItem;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SmokingRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.function.IntUnaryOperator;

public final class MicrowaveBlock extends ElectronicsBlock implements EnergyConsumer {
    public static final ItemStackKey INPUT = new ItemStackKey("microwave_input");
    public static final ItemStackKey OUTPUT = new ItemStackKey("microwave_output");
    public static final IntegerKey PROGRESS = new IntegerKey("microwave_progress");
    public static final IntegerKey TARGET = new IntegerKey("microwave_target");
    private static final ItemStackKey RESULT = new ItemStackKey("microwave_result");
    private static final BlockFaceKey FRONT = new BlockFaceKey("microwave_front");
    private static final int FOOD_COST = 600;
    private static final int ORE_COST = 200;
    private static final Set<Material> EXTRA_ORES = Set.of(Material.ANCIENT_DEBRIS,
            Material.RAW_IRON, Material.RAW_COPPER, Material.RAW_GOLD,
            Material.RAW_IRON_BLOCK, Material.RAW_COPPER_BLOCK, Material.RAW_GOLD_BLOCK);
    private static final Key MODEL = Key.key("electronics", "microwave");
    private static final BlockDisplay DISPLAY = new SimpleBlockDisplay(
            ItemStackUtils.builder(Material.IRON_BLOCK).itemModel(MODEL).build()) {
        @Override
        protected float entityYaw(@NotNull BaseElectronicsBlockData<?> data) {
            AxisX front = switch (data.getDataOrDefault(FRONT, BlockFace.SOUTH)) {
                case WEST -> AxisX.WEST;
                case NORTH -> AxisX.NORTH;
                case EAST -> AxisX.EAST;
                default -> AxisX.SOUTH;
            };
            // ItemDisplay turns the model's north-facing front toward south at yaw zero.
            return (front.yaw + 90) % 360;
        }
    };


    public MicrowaveBlock(String name, BlockProperties properties) {
        super(name, properties);
    }

    @Override
    public @NotNull BaseElectronicsBlockData<?> createBlockData(@NotNull Location location, @NotNull ElectronicsItem item,
                                                               @NotNull ItemStack itemStack, @NotNull BlockFace placerFacing) {
        var data = super.createBlockData(location, item, itemStack);
        data.setData(FRONT, placerFacing.getOppositeFace());
        return data;
    }

    @Override
    public int energyInputLimit() {
        return 20;
    }

    @Override
    public int energyInputLimit(BaseElectronicsBlockData<?> data) {
        int level = data.getDataOrDefault(TARGET, 0) > 0
                ? MachineUpgrades.cycleOverclockers(data) : MachineUpgrades.overclockers(data);
        return MachineUpgrades.inputLimit(energyInputLimit(), level);
    }

    @Override
    public boolean canInput(BaseElectronicsBlockData<?> data, BlockFace face) {
        int target = data.getDataOrDefault(TARGET, 0);
        if (target > 0) return target > data.getDataOrDefault(PROGRESS, 0);
        ItemStack input = data.getData(INPUT);
        ItemStack output = data.getData(OUTPUT);
        return MachineUpgrades.autoProcessing(data) && input != null && input.getType().isEdible()
                && (output == null || output.getAmount() < output.getMaxStackSize());
    }

    @Override
    public IntUnaryOperator createEnergyInput(World world, RegionFile region, BaseElectronicsBlockData<?> data) {
        var input = createEnergyInput(world, data);
        return offered -> {
            boolean idle = data.getDataOrDefault(TARGET, 0) == 0;
            int used = input.applyAsInt(offered);
            if (used > 0) {
                region.markDirty();
                if (idle) {
                    Location center = blockLocation(world, data).toCenterLocation();
                    world.playSound(center, "electronics:microwave.start", SoundCategory.BLOCKS, 0.7f, 1);
                }
                playPoweredSound(world, data);
            }
            return used;
        };
    }

    private void playPoweredSound(World world, BaseElectronicsBlockData<?> data) {
        int target = data.getDataOrDefault(TARGET, 0);
        if (data.getDataOrDefault(PROGRESS, 0) >= target) {
            if (isOreCycle(data, target)) {
                Location center = blockLocation(world, data).toCenterLocation();
                world.playSound(center, "electronics:microwave.spark", SoundCategory.BLOCKS, 0.85f, 1);
            }
            return;
        }

        MachineRunningSound.play(world, data);
    }

    public static void changeInput(BaseElectronicsBlockData<?> data, ItemStack input) {
        ItemStack previous = data.getData(INPUT);
        if (input == null || input.isEmpty()) {
            data.removeData(INPUT);
        } else {
            data.setData(INPUT, input);
        }
        if (previous == null || input == null || input.isEmpty() || !previous.isSimilar(input)) {
            clearCycle(data);
        }
    }

    private static void clearCycle(BaseElectronicsBlockData<?> data) {
        data.removeData(TARGET);
        data.removeData(MachineUpgrades.CYCLE_OVERCLOCKERS);
        data.removeData(PROGRESS);
        data.removeData(RESULT);
        MachineRunningSound.reset(data);
    }

    private static Location blockLocation(World world, BaseElectronicsBlockData<?> data) {
        var position = data.getBaseProperties();
        return new Location(world, position.x(), position.y(), position.z());
    }

    @Override
    public IntUnaryOperator createEnergyInput(World world, BaseElectronicsBlockData<?> data) {
        return offered -> {
            if (offered <= 0) return 0;
            if (data.getDataOrDefault(TARGET, 0) == 0
                    && (!MachineUpgrades.autoProcessing(data) || start(data, false) != StartResult.STARTED)) return 0;
            int progress = data.getDataOrDefault(PROGRESS, 0);
            int used = Math.min(offered, data.getDataOrDefault(TARGET, 0) - progress);
            if (used <= 0) return 0;
            data.setData(PROGRESS, progress + used);
            return used;
        };
    }

    public enum StartResult { STARTED, BUSY, UNSUPPORTED, OUTPUT_FULL }

    public static StartResult start(BaseElectronicsBlockData<?> data) {
        return start(data, true);
    }

    private static boolean isOreCycle(BaseElectronicsBlockData<?> data, int target) {
        // An in-flight cycle may still have the higher target saved by the old cost formula.
        int legacyOreCost = ORE_COST * (4 + MachineUpgrades.cycleOverclockers(data)) / 4;
        return data.getData(RESULT) == null && (target == ORE_COST || target == legacyOreCost);
    }

    private static StartResult start(BaseElectronicsBlockData<?> data, boolean allowOre) {
        if (data.getDataOrDefault(TARGET, 0) > 0) return StartResult.BUSY;
        ItemStack input = data.getData(INPUT);
        if (input == null || input.isEmpty()) return StartResult.UNSUPPORTED;

        Material material = input.getType();
        boolean ore = material.name().endsWith("_ORE") || EXTRA_ORES.contains(material);
        if (ore && !allowOre) return StartResult.UNSUPPORTED;
        ItemStack result = ore ? null : foodResult(input);
        if (!ore && result == null) return StartResult.UNSUPPORTED;
        if (result != null && !fits(data.getData(OUTPUT), result)) return StartResult.OUTPUT_FULL;

        if (result != null) data.setData(RESULT, result);
        data.setData(PROGRESS, 0);
        int level = MachineUpgrades.overclockers(data);
        data.setData(MachineUpgrades.CYCLE_OVERCLOCKERS, level);
        data.setData(TARGET, ore ? ORE_COST : FOOD_COST);
        return StartResult.STARTED;
    }

    private static ItemStack foodResult(ItemStack input) {
        if (!input.getType().isEdible()) return null;
        ItemStack furnaceResult = null;
        var recipes = Bukkit.recipeIterator();
        while (recipes.hasNext()) {
            var recipe = recipes.next();
            if (recipe instanceof SmokingRecipe smoking
                    && smoking.getKey().getNamespace().equals("minecraft")
                    && smoking.getResult().getType().isEdible() && smoking.getInputChoice().test(input)) {
                return smoking.getResult();
            }
            if (furnaceResult == null && recipe instanceof FurnaceRecipe furnace
                    && furnace.getKey().getNamespace().equals("minecraft")
                    && furnace.getResult().getType().isEdible() && furnace.getInputChoice().test(input)) {
                furnaceResult = furnace.getResult();
            }
        }
        return furnaceResult;
    }

    private static boolean fits(ItemStack output, ItemStack result) {
        return (output == null || output.isSimilar(result))
                && result.getAmount() + (output == null ? 0 : output.getAmount()) <= result.getMaxStackSize();
    }

    @Override
    public void tick(@NotNull RegionFile region, @NotNull World world, @NotNull BaseElectronicsBlockData<?> data) {
        int target = data.getDataOrDefault(TARGET, 0);
        if (target == 0 || data.getDataOrDefault(PROGRESS, 0) < target) return;

        ItemStack input = data.getData(INPUT);
        ItemStack result = data.getData(RESULT);
        ItemStack output = data.getData(OUTPUT);
        if (input != null && result != null && !fits(output, result)) return;

        boolean ore = isOreCycle(data, target);
        clearCycle(data);
        region.markDirty();
        if (input == null || input.isEmpty()) return;
        if (input.getAmount() == 1) {
            data.removeData(INPUT);
        } else {
            data.setData(INPUT, input.asQuantity(input.getAmount() - 1));
        }

        if (ore) {
            world.createExplosion(blockLocation(world, data).toCenterLocation(), 2.5f, true);
        } else if (result != null) {
            data.setData(OUTPUT, result.asQuantity(result.getAmount() + (output == null ? 0 : output.getAmount())));
            Location center = blockLocation(world, data).toCenterLocation();
            world.playSound(center, "electronics:microwave.done", SoundCategory.BLOCKS, 0.8f, 1);
        }
    }

    @Override
    protected @NotNull InteractResult interactWithoutItem(@NotNull BlockInteractData data) {
        data.electronics().openMicrowaveMenu(data);
        return InteractResult.SUCCESS;
    }

    @Override
    public void onRemove(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> data) {
        MachineUpgrades.drop(location, data);
        MachineRunningSound.reset(data);
        drop(location, data.removeData(INPUT));
        drop(location, data.removeData(OUTPUT));
    }

    private static void drop(Location location, ItemStack item) {
        if (item != null && !item.isEmpty()) {
            location.getWorld().dropItemNaturally(location.toCenterLocation(), item);
        }
    }

    @Override
    public @NotNull BlockDisplay getBlockDisplay() {
        return DISPLAY;
    }

    @Override
    public @NotNull ItemStack defaultItemStack() {
        return ItemStackUtils.builder(Material.IRON_BLOCK).itemModel(MODEL).build();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.electronics.microwave");
    }
}
