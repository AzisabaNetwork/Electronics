package net.azisaba.electronics.world.block;

import net.azisaba.electronics.util.ItemStackUtils;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.ElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class GeneratorBlock extends ElectronicsBlock implements EnergyStorage {
    private static final BlockDisplay BLOCK_DISPLAY =
            BlockDisplay.simple(
                    ItemStackUtils.builder(Material.IRON_BLOCK)
                            .itemModel(Key.key("electronics", "generator"))
                            .build());

    public static final int MAX_STORED_ENERGY = 24000;
    private static final int ENERGY_PER_TICK = 10;
    public static final ItemStackKey FUEL = new ItemStackKey("fuel");
    public static final IntegerKey TOTAL_BURN_TIME = new IntegerKey("total_burn_time");
    public static final IntegerKey BURN_TIME = new IntegerKey("burn_time");
    public static final IntegerKey STORED_ENERGY = new IntegerKey("stored_energy");

    public GeneratorBlock(@NotNull String name, @NotNull BlockProperties properties) {
        super(name, properties);
    }

    @Override
    public IntegerKey energyKey() {
        return STORED_ENERGY;
    }

    @Override
    public int energyCapacity() {
        return MAX_STORED_ENERGY;
    }

    @Override
    public int energyOutputLimit() {
        return ENERGY_PER_TICK;
    }

    @Override
    public boolean canOutput(BaseElectronicsBlockData<?> data, BlockFace face) {
        return face.isCartesian();
    }

    @Override
    protected @NotNull InteractResult interactWithoutItem(@NotNull BlockInteractData data) {
        if (!(data.data() instanceof ElectronicsBlockData)) {
            return InteractResult.PASS;
        }
        data.electronics().openGeneratorMenu(data);
        return InteractResult.SUCCESS;
    }

    @Override
    public void tick(@NotNull RegionFile region, @NotNull World world, @NotNull BaseElectronicsBlockData<?> blockData) {
        int energy = blockData.getDataOrDefault(STORED_ENERGY, 0);
        if (energy >= MAX_STORED_ENERGY) return;

        int remaining = blockData.getDataOrDefault(BURN_TIME, 0);
        if (remaining <= 0) {
            ItemStack fuel = blockData.getData(FUEL);
            if (fuel == null || fuel.isEmpty()) return;

            var nativeFuel = CraftItemStack.unwrap(fuel);
            remaining = ((CraftWorld) world).getHandle().fuelValues().burnDuration(nativeFuel);
            if (remaining <= 0) return;

            ItemStack remainder = CraftItemStack.asBukkitCopy(nativeFuel.getItem().getCraftingRemainder());
            if (fuel.getAmount() > 1) {
                blockData.setData(FUEL, fuel.asQuantity(fuel.getAmount() - 1));
                if (!remainder.isEmpty()) {
                    var position = blockData.getBaseProperties();
                    world.dropItemNaturally(new Location(world, position.x(), position.y(), position.z()).toCenterLocation(), remainder);
                }
            } else if (remainder.isEmpty()) {
                blockData.removeData(FUEL);
            } else {
                blockData.setData(FUEL, remainder);
            }
            blockData.setData(TOTAL_BURN_TIME, remaining);
        }

        blockData.setData(BURN_TIME, remaining - 1);
        blockData.setData(STORED_ENERGY, Math.min(MAX_STORED_ENERGY, Math.max(0, energy) + ENERGY_PER_TICK));
        region.markDirty();
    }

    @Override
    public void onRemove(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> blockData) {
        ItemStack fuel = blockData.removeData(FUEL);
        if (fuel != null && !fuel.isEmpty()) {
            location.getWorld().dropItemNaturally(location.toCenterLocation(), fuel);
        }
    }

    @Override
    public @NotNull BlockDisplay getBlockDisplay() {
        return BLOCK_DISPLAY;
    }

    @Override
    public @NotNull ItemStack defaultItemStack() {
        return ItemStackUtils.builder(Material.IRON_BLOCK)
                .itemModel(Key.key("electronics", "generator"))
                .build();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.electronics.generator");
    }
}
