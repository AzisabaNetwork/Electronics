package net.azisaba.electronics.world.block.state.key;

import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public final class IntegerKey extends BlockDataKey<Integer> {
    public static final Codec<IntegerKey> CODEC =
            Codec.<IntegerKey>builder()
                    .group(Codec.STRING.fieldOf("name").getter(IntegerKey::getName))
                    .build(IntegerKey::new);

    public IntegerKey(@NotNull String name) {
        super(name);
    }

    @Override
    public @NotNull Codec<Integer> valueCodec() {
        return Codec.INT;
    }

    @Override
    public @NotNull Class<Integer> getValueType() {
        return Integer.class;
    }

    @Override
    public @NotNull Codec<? extends BlockDataKey<Integer>> codec() {
        return CODEC;
    }

    @Override
    public @NotNull String toString() {
        return "IntegerKey";
    }
}
