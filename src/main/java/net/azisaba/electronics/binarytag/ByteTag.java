package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record ByteTag(byte value) implements Tag {
    public static final Codec<ByteTag> CODEC =
            Codec.<ByteTag>builder()
                    .group(Codec.BYTE.fieldOf("value").getter(ByteTag::value))
                    .build(ByteTag::new)
                    .named("IntTag");

    @Contract("_ -> new")
    public static @NotNull ByteTag of(byte value) {
        return new ByteTag(value);
    }

    @Override
    public @NotNull Codec<ByteTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull ByteTag copy() {
        return new ByteTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return net.minecraft.nbt.ByteTag.valueOf(value);
    }
}
