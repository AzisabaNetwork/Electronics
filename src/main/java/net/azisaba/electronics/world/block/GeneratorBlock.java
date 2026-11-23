package net.azisaba.electronics.world.block;

import io.papermc.paper.datacomponent.item.CustomModelData;
import net.azisaba.electronics.util.ItemStackUtils;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.state.ElectronicsBlockData;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("UnstableApiUsage")
public class GeneratorBlock extends ElectronicsBlock {
    private static final BlockDisplay BLOCK_DISPLAY =
            BlockDisplay.simple(
                    ItemStackUtils.builder(Material.IRON_BLOCK)
                            .customModelData(CustomModelData.customModelData().addString("e9s_generator").build())
                            .build());

    public GeneratorBlock(@NotNull String name, @NotNull BlockProperties properties) {
        super(name, properties);
    }

    @Override
    protected @NotNull InteractResult interactWithoutItem(@NotNull BlockInteractData data) {
        if (!(data.data() instanceof ElectronicsBlockData blockData)) {
            return InteractResult.PASS;
        }
        return InteractResult.SUCCESS;
    }

    @Override
    public @NotNull BlockDisplay getBlockDisplay() {
        return BLOCK_DISPLAY;
    }

    @Override
    public @NotNull Material getItemMaterial() {
        return Material.IRON_BLOCK;
    }
}
