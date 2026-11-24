package net.azisaba.electronics.world.block;

import io.papermc.paper.datacomponent.item.CustomModelData;
import net.azisaba.electronics.util.ItemStackUtils;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.ElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("UnstableApiUsage")
public class BasicEnergyCubeBlock extends ElectronicsBlock {
    private static final BlockDisplay BLOCK_DISPLAY =
            BlockDisplay.simple(
                    ItemStackUtils.builder(Material.WAXED_COPPER_BLOCK)
                            .customModelData(CustomModelData.customModelData().addString("e9s_energy_cube").build())
                            .build());

    public static final int MAX_STORED_ENERGY = 400000;
    private static final int MAX_ENERGY_TRANSFER_PER_TICK = 128;
    public static final IntegerKey STORED_ENERGY = new IntegerKey("stored_energy");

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
    public void tick(@NotNull RegionFile region, @NotNull World world, @NotNull BaseElectronicsBlockData<?> blockData) {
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
