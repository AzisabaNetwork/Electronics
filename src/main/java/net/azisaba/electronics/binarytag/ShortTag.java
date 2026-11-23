package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record ShortTag(short value) implements Tag {
    public static final Codec<ShortTag> CODEC =
            Codec.<ShortTag>builder()
                    .group(Codec.SHORT.fieldOf("value").getter(ShortTag::value))
                    .build(ShortTag::new)
                    .named("ShortTag");

    @Contract("_ -> new")
    public static @NotNull ShortTag of(short value) {
        return new ShortTag(value);
    }

    @Override
    public @NotNull Codec<ShortTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull ShortTag copy() {
        return new ShortTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return net.minecraft.nbt.ShortTag.valueOf(value);
    }
}
