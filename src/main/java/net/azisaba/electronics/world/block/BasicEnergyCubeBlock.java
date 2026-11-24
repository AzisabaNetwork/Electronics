package net.azisaba.electronics.world.block;

import io.papermc.paper.datacomponent.item.CustomModelData;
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
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class BasicEnergyCubeBlock extends ElectronicsBlock implements EnergyStorage {
    private static final NamespacedKey ITEM_STORED_ENERGY = new NamespacedKey("electronics", "stored_energy");
    private static final EnergyCubeBlockDisplay BLOCK_DISPLAY =
            new EnergyCubeBlockDisplay(
                    ItemStackUtils.builder(Material.WAXED_COPPER_BLOCK)
                            .customModelData(CustomModelData.customModelData().addString("e9s_energy_cube").build())
                            .build());

    public static final int MAX_STORED_ENERGY = 500000;
    private static final int MAX_ENERGY_TRANSFER_PER_TICK = 250;
    public static final IntegerKey STORED_ENERGY = new IntegerKey("stored_energy");
    public static final BlockFaceKey OUTPUT_FACE = new BlockFaceKey("output_face");

    public BasicEnergyCubeBlock(@NotNull String name, @NotNull BlockProperties properties) {
        super(name, properties);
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
        int energy = Math.clamp(blockData.getDataOrDefault(STORED_ENERGY, 0), 0, MAX_STORED_ENERGY);
        if (energy > 0) {
            itemStack.editPersistentDataContainer(tags -> tags.set(ITEM_STORED_ENERGY, PersistentDataType.INTEGER, energy));
        }
        itemStack.lore(List.of(Component.text("Stored energy: %d / %d %s".formatted(energy, MAX_STORED_ENERGY, Identifiers.ENERGY_UNIT))));
    }

    @Override
    public @NotNull BaseElectronicsBlockData<?> createBlockData(@NotNull Location location, @NotNull ElectronicsItem item,
                                                                @NotNull ItemStack itemStack) {
        BaseElectronicsBlockData<?> data = super.createBlockData(location, item, itemStack);
        int energy = itemStack.getPersistentDataContainer().getOrDefault(ITEM_STORED_ENERGY, PersistentDataType.INTEGER, 0);
        if (energy > 0) {
            data.setData(STORED_ENERGY, Math.min(energy, MAX_STORED_ENERGY));
        }
        return data;
    }

    @Override
    public int energyCapacity() {
        return MAX_STORED_ENERGY;
    }

    @Override
    public int energyOutputLimit() {
        return MAX_ENERGY_TRANSFER_PER_TICK;
    }

    @Override
    public int energyInputLimit() {
        return MAX_ENERGY_TRANSFER_PER_TICK;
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
    public @NotNull Material getItemMaterial() {
        return Material.WAXED_COPPER_BLOCK;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.text("Basic Energy Cube");
    }
}
