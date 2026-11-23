package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record DoubleTag(double value) implements Tag {
    public static final Codec<DoubleTag> CODEC =
            Codec.<DoubleTag>builder()
                    .group(Codec.DOUBLE.fieldOf("value").getter(DoubleTag::value))
                    .build(DoubleTag::new)
                    .named("DoubleTag");

    @Contract("_ -> new")
    public static @NotNull DoubleTag of(double value) {
        return new DoubleTag(value);
    }

    @Override
    public @NotNull Codec<DoubleTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull DoubleTag copy() {
        return new DoubleTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return net.minecraft.nbt.DoubleTag.valueOf(value);
    }
}
