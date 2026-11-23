package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record FloatTag(float value) implements Tag {
    public static final Codec<FloatTag> CODEC =
            Codec.<FloatTag>builder()
                    .group(Codec.FLOAT.fieldOf("value").getter(FloatTag::value))
                    .build(FloatTag::new)
                    .named("FloatTag");

    @Contract("_ -> new")
    public static @NotNull FloatTag of(float value) {
        return new FloatTag(value);
    }

    @Override
    public @NotNull Codec<FloatTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull FloatTag copy() {
        return new FloatTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return net.minecraft.nbt.FloatTag.valueOf(value);
    }
}
