package net.azisaba.electronics.binarytag;

import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record IntArrayTag(int[] value) implements Tag {
    public static final Codec<IntArrayTag> CODEC =
            Codec.<IntArrayTag>builder()
                    .group(Codec.array(Codec.INT).fieldOf("value").getter(tag -> ArrayUtils.toObject(tag.value)))
                    .build(array -> new IntArrayTag(ArrayUtils.toPrimitive(array)))
                    .named("IntArrayTag");

    @Contract("_ -> new")
    public static @NotNull IntArrayTag of(int[] value) {
        return new IntArrayTag(value);
    }

    @Override
    public @NotNull Codec<IntArrayTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull IntArrayTag copy() {
        return new IntArrayTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return new net.minecraft.nbt.IntArrayTag(value);
    }
}
