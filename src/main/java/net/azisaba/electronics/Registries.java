package net.azisaba.electronics;

import net.azisaba.electronics.binarytag.Tag;
import net.azisaba.electronics.recipe.InfuserInput;
import net.azisaba.electronics.util.Registry;
import net.azisaba.electronics.world.block.ElectronicsBlock;
import net.azisaba.electronics.world.block.ElectronicsBlocks;
import net.azisaba.electronics.world.block.RedstoneInfuserBlock;
import net.azisaba.electronics.world.block.state.key.BlockDataKey;
import net.azisaba.electronics.world.block.state.BlockDataTypes;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.BlockDataKeyTypes;
import net.azisaba.electronics.world.item.ElectronicsItem;
import net.azisaba.electronics.world.item.ElectronicsItems;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public class Registries {
    public static final Registry<ElectronicsBlock> BLOCK = new Registry<>(ElectronicsBlock.class);
    public static final Registry<ElectronicsItem> ITEM = new Registry<>(ElectronicsItem.class);
    public static final Registry<Codec<? extends BaseElectronicsBlockData<?>>> BLOCK_DATA_TYPE = new Registry<>();
    public static final Registry<Codec<? extends BlockDataKey<?>>> BLOCK_DATA_KEY_TYPE = new Registry<>();
    public static final Registry<Codec<? extends Tag>> TAG_TYPES = new Registry<>();
    public static final Registry<InfuserInput> REDSTONE_INFUSER_RECIPES = new Registry<>();

    public static void bootstrap() {
        ElectronicsBlocks.bootstrap();
        ElectronicsItems.bootstrap();
        BlockDataTypes.bootstrap();
        BlockDataKeyTypes.bootstrap();
        Tag.bootstrapRegistry();
        RedstoneInfuserBlock.bootstrap();
        BLOCK.freeze();
        ITEM.freeze();
        BLOCK_DATA_TYPE.freeze();
        BLOCK_DATA_KEY_TYPE.freeze();
        TAG_TYPES.freeze();
        REDSTONE_INFUSER_RECIPES.freeze();
    }
}
