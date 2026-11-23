package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record IntTag(int value) implements Tag {
    public static final Codec<IntTag> CODEC =
            Codec.<IntTag>builder()
                    .group(Codec.INT.fieldOf("value").getter(IntTag::value))
                    .build(IntTag::new)
                    .named("IntTag");

    @Contract("_ -> new")
    public static @NotNull IntTag of(int value) {
        return new IntTag(value);
    }

    @Override
    public @NotNull Codec<IntTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull IntTag copy() {
        return new IntTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return net.minecraft.nbt.IntTag.valueOf(value);
    }
}
