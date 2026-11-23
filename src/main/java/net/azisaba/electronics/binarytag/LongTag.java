package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record LongTag(long value) implements Tag {
    public static final Codec<LongTag> CODEC =
            Codec.<LongTag>builder()
                    .group(Codec.LONG.fieldOf("value").getter(LongTag::value))
                    .build(LongTag::new)
                    .named("LongTag");

    @Contract("_ -> new")
    public static @NotNull LongTag of(long value) {
        return new LongTag(value);
    }

    @Override
    public @NotNull Codec<LongTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull LongTag copy() {
        return new LongTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return net.minecraft.nbt.LongTag.valueOf(value);
    }
}
