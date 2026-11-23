package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public record BooleanTag(boolean value) implements Tag {
    public static final Codec<BooleanTag> CODEC =
            Codec.<BooleanTag>builder()
                    .group(Codec.BOOLEAN.fieldOf("value").getter(BooleanTag::value))
                    .build(BooleanTag::new)
                    .named("BooleanTag");

    @Contract("_ -> new")
    public static @NotNull BooleanTag of(boolean value) {
        return new BooleanTag(value);
    }

    @Override
    public @NotNull Codec<BooleanTag> codec() {
        return CODEC;
    }

    @Override
    public @NotNull BooleanTag copy() {
        return new BooleanTag(value);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return net.minecraft.nbt.ByteTag.valueOf(value);
    }
}
