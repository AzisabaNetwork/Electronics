package net.azisaba.electronics.binarytag;

import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record LongArrayTag(long[] value) implements Tag {
    public static final Codec<LongArrayTag> CODEC =
            Codec.<LongArrayTag>builder()
                    .group(Codec.array(Codec.LONG).fieldOf("value").getter(tag -> ArrayUtils.toObject(tag.value)))
                    .build(array -> new LongArrayTag(ArrayUtils.toPrimitive(array)))
                    .named("LongArrayTag");

    @Contract("_ -> new")
    public static @NotNull LongArrayTag of(long[] value) {
        return new LongArrayTag(value);
    }

    @Override
    public @NotNull Codec<LongArrayTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull LongArrayTag copy() {
        return new LongArrayTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return new net.minecraft.nbt.LongArrayTag(value);
    }
}
