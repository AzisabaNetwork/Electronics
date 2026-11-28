package net.azisaba.electronics.world.block;

import net.azisaba.electronics.Identifiers;
import net.azisaba.electronics.util.ItemStackUtils;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.display.EnergyCubeBlockDisplay;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.ElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.BlockFaceKey;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.item.ElectronicsItem;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class EnergyCubeBlock extends ElectronicsBlock implements EnergyStorage {
    private static final NamespacedKey ITEM_STORED_ENERGY = new NamespacedKey("electronics", "stored_energy");
    private static final EnergyCubeBlockDisplay BLOCK_DISPLAY =
            new EnergyCubeBlockDisplay(
                    ItemStackUtils.builder(Material.IRON_BLOCK)
                            .itemModel(Key.key("electronics", "energy_cube"))
                            .build());

    public static final IntegerKey STORED_ENERGY = new IntegerKey("stored_energy");
    public static final BlockFaceKey OUTPUT_FACE = new BlockFaceKey("output_face");
    private final Tier tier;

    public EnergyCubeBlock(@NotNull String name, @NotNull BlockProperties properties, @NotNull Tier tier) {
        super(name, properties);
        this.tier = tier;
    }

    public @NotNull Tier getTier() {
        return tier;
    }

    public int getMaxStoredEnergy() {
        return tier.maxStoredEnergy;
    }

    public int getMaxEnergyTransferPerTick() {
        return tier.maxEnergyTransferPerTick;
    }

    @Override
    protected @NotNull InteractResult interactWithoutItem(@NotNull BlockInteractData data) {
        if (!(data.data() instanceof ElectronicsBlockData)) {
            return InteractResult.PASS;
        }
        data.electronics().openEnergyCubeMenu(data);
        return InteractResult.SUCCESS;
    }

    @Override
    public IntegerKey energyKey() {
        return STORED_ENERGY;
    }

    @Override
    public void writeRecoveryData(@NotNull ItemStack itemStack, @NotNull BaseElectronicsBlockData<?> blockData) {
        int energy = Math.clamp(blockData.getDataOrDefault(STORED_ENERGY, 0), 0, getMaxStoredEnergy());
        if (energy > 0) {
            itemStack.editPersistentDataContainer(tags -> tags.set(ITEM_STORED_ENERGY, PersistentDataType.INTEGER, energy));
        }
        itemStack.lore(List.of(
                Component.text("蓄電量: %,d / %,d %s".formatted(energy, getMaxStoredEnergy(), Identifiers.ENERGY_UNIT), NamedTextColor.WHITE)
                        .decoration(TextDecoration.ITALIC, false)
        ));
    }

    @Override
    public @NotNull BaseElectronicsBlockData<?> createBlockData(@NotNull Location location, @NotNull ElectronicsItem item,
                                                                @NotNull ItemStack itemStack) {
        BaseElectronicsBlockData<?> data = super.createBlockData(location, item, itemStack);
        int energy = itemStack.getPersistentDataContainer().getOrDefault(ITEM_STORED_ENERGY, PersistentDataType.INTEGER, 0);
        if (energy > 0) {
            data.setData(STORED_ENERGY, Math.min(energy, getMaxStoredEnergy()));
        }
        return data;
    }

    @Override
    public int energyCapacity() {
        return getMaxStoredEnergy();
    }

    @Override
    public int energyOutputLimit() {
        return getMaxEnergyTransferPerTick();
    }

    @Override
    public int energyInputLimit() {
        return getMaxEnergyTransferPerTick();
    }

    @Override
    public boolean canOutput(BaseElectronicsBlockData<?> data, BlockFace face) {
        return face == data.getData(OUTPUT_FACE);
    }

    @Override
    public @NotNull InteractResult onWrench(@NotNull BlockInteractData data) {
        BlockFace face = data.clickedFace();
        if (face == null || !face.isCartesian()) return InteractResult.PASS;

        data.data().setData(OUTPUT_FACE, face);
        data.electronics().getRegion(data.location()).markDirty();
        BLOCK_DISPLAY.updateOutputFace(data.location(), data.data());
        return InteractResult.SUCCESS;
    }

    @Override
    public @NotNull BlockDisplay getBlockDisplay() {
        return BLOCK_DISPLAY;
    }

    @Override
    public @NotNull ItemStack defaultItemStack() {
        return ItemStackUtils.builder(Material.IRON_BLOCK)
                .itemModel(Key.key("electronics", "energy_cube"))
                .build();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.electronics." + tier.name().toLowerCase() + "_energy_cube");
    }

    public enum Tier {
        BASIC(500_000, 500),
        ADVANCED(2_000_000, 2_000),
        ;

        public final int maxStoredEnergy;
        public final int maxEnergyTransferPerTick;

        Tier(int maxStoredEnergy, int maxEnergyTransferPerTick) {
            this.maxStoredEnergy = maxStoredEnergy;
            this.maxEnergyTransferPerTick = maxEnergyTransferPerTick;
        }

        public @NotNull EnergyCubeBlock create(@NotNull String name, @NotNull BlockProperties properties) {
            return new EnergyCubeBlock(name, properties, this);
        }
    }
}
