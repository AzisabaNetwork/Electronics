package net.azisaba.electronics.binarytag;

import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record ByteArrayTag(byte[] value) implements Tag {
    public static final Codec<ByteArrayTag> CODEC =
            Codec.<ByteArrayTag>builder()
                    .group(Codec.array(Codec.BYTE).fieldOf("value").getter(tag -> ArrayUtils.toObject(tag.value)))
                    .build(array -> new ByteArrayTag(ArrayUtils.toPrimitive(array)))
                    .named("ByteArrayTag");

    @Contract("_ -> new")
    public static @NotNull ByteArrayTag of(byte[] value) {
        return new ByteArrayTag(value);
    }

    @Override
    public @NotNull Codec<ByteArrayTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull ByteArrayTag copy() {
        return new ByteArrayTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return new net.minecraft.nbt.ByteArrayTag(value);
    }
}
