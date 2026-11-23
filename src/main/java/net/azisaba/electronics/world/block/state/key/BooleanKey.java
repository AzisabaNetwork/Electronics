package net.azisaba.electronics.world.block.state.key;

import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public final class BooleanKey extends BlockDataKey<Boolean> {
    public static final Codec<BooleanKey> CODEC =
            Codec.<BooleanKey>builder()
                    .group(Codec.STRING.fieldOf("name").getter(BooleanKey::getName))
                    .build(BooleanKey::new);

    public BooleanKey(@NotNull String name) {
        super(name);
    }

    @Override
    public @NotNull Codec<Boolean> valueCodec() {
        return Codec.BOOLEAN;
    }

    @Override
    public @NotNull Class<Boolean> getValueType() {
        return Boolean.class;
    }

    @Override
    public @NotNull Codec<? extends BlockDataKey<Boolean>> codec() {
        return CODEC;
    }

    @Override
    public @NotNull String toString() {
        return "BooleanKey";
    }
}
