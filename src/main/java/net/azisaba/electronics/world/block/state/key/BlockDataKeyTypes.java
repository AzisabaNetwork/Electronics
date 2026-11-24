package net.azisaba.electronics.world.block.state.key;

import net.azisaba.electronics.Registries;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public class BlockDataKeyTypes {
    public static final Codec<BlockDataKey<?>> CODEC = BlockDataKey.CODEC;
    public static final Codec<BooleanKey> BOOLEAN = register("boolean", BooleanKey.CODEC);
    public static final Codec<IntegerKey> INTEGER = register("integer", IntegerKey.CODEC);
    public static final Codec<ItemStackKey> ITEM_STACK = register("item_stack", ItemStackKey.CODEC);
    public static final Codec<BlockFaceKey> BLOCK_FACE = register("block_face", BlockFaceKey.CODEC);

    public static <C extends Codec<? extends BlockDataKey<?>>> C register(@NotNull String name, @NotNull C codec) {
        Registries.BLOCK_DATA_KEY_TYPE.register(name, codec);
        return codec;
    }

    public static void bootstrap() {}
}
