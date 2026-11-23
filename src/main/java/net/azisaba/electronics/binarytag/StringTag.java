package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record StringTag(@NotNull String value) implements Tag {
    public static final Codec<StringTag> CODEC =
            Codec.<StringTag>builder()
                    .group(Codec.STRING.fieldOf("value").getter(StringTag::value))
                    .build(StringTag::new)
                    .named("StringTag");

    @Contract("_ -> new")
    public static @NotNull StringTag of(@NotNull String value) {
        return new StringTag(value);
    }

    @Override
    public @NotNull Codec<StringTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull StringTag copy() {
        return new StringTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return net.minecraft.nbt.StringTag.valueOf(value);
    }
}
