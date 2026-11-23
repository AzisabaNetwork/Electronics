package net.azisaba.electronics.world.block.state;

import net.azisaba.electronics.serialization.codec.ExtraCodecs;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record BlockDataBaseProperties(@NotNull String ownerBlockId, int x, int y, int z) {
    public static final Codec<BlockDataBaseProperties> CODEC =
            Codec.<BlockDataBaseProperties>builder()
                    .group(
                            Codec.STRING.fieldOf("ownerBlockId").getter(BlockDataBaseProperties::ownerBlockId),
                            Codec.INT.fieldOf("x").getter(BlockDataBaseProperties::x),
                            Codec.INT.fieldOf("y").getter(BlockDataBaseProperties::y),
                            Codec.INT.fieldOf("z").getter(BlockDataBaseProperties::z)
                    )
                    .build(BlockDataBaseProperties::new);

    public byte @NotNull [] serializeAsBytes() {
        return ExtraCodecs.encodeToBytes(CODEC, this);
    }

    public static @NotNull BlockDataBaseProperties deserializeFromBytes(byte @NotNull [] bytes) {
        return ExtraCodecs.decodeFromBytes(CODEC, bytes);
    }
}
