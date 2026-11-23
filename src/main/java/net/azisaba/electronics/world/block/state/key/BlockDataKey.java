package net.azisaba.electronics.world.block.state.key;

import net.azisaba.electronics.Registries;
import net.azisaba.electronics.serialization.codec.ExtraCodecs;
import net.azisaba.electronics.util.CodecSerializable;
import net.azisaba.electronics.util.Named;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

import java.util.Objects;
import java.util.function.Function;

public abstract class BlockDataKey<V> implements CodecSerializable<BlockDataKey<V>>, Named {
    public static final Codec<BlockDataKey<?>> CODEC = ExtraCodecs.dispatch(Registries.BLOCK_DATA_KEY_TYPE.byNameCodec(), BlockDataKey::codec, Function.identity());
    private final String name;

    public BlockDataKey(@NotNull String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    @Override
    public final @NotNull String getName() {
        return name;
    }

    @NotNull
    public abstract Codec<V> valueCodec();

    @NotNull
    public abstract Class<V> getValueType();

    @Override
    public final boolean equals(Object other) {
        return other instanceof BlockDataKey<?> key
                && getClass() == key.getClass()
                && name.equals(key.name);
    }

    @Override
    public final int hashCode() {
        return 31 * getClass().hashCode() + name.hashCode();
    }

    @Override
    public @NotNull String toString() {
        return getName();
        //return "BlockDataKey<" + getValueType().getSimpleName() + ">[" + getName() + "]";
    }
}
