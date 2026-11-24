package net.azisaba.electronics.world.block.state.key;

import net.azisaba.electronics.serialization.codec.ExtraCodecs;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public final class BlockFaceKey extends BlockDataKey<BlockFace> {
    public static final Codec<BlockFaceKey> CODEC =
            Codec.<BlockFaceKey>builder()
                    .group(Codec.STRING.fieldOf("name").getter(BlockFaceKey::getName))
                    .build(BlockFaceKey::new);

    public BlockFaceKey(@NotNull String name) {
        super(name);
    }

    @Override
    public @NotNull Codec<BlockFace> valueCodec() {
        return ExtraCodecs.BLOCK_FACE;
    }

    @Override
    public @NotNull Class<BlockFace> getValueType() {
        return BlockFace.class;
    }

    @Override
    public @NotNull Codec<? extends BlockDataKey<BlockFace>> codec() {
        return CODEC;
    }
}
