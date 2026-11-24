package net.azisaba.electronics.world.block.state;

import net.azisaba.electronics.Registries;
import net.azisaba.electronics.serialization.codec.CodecBlockStateProperties;
import net.azisaba.electronics.serialization.codec.ExtraCodecs;
import net.azisaba.electronics.util.CodecSerializable;
import net.azisaba.electronics.util.Named;
import net.azisaba.electronics.world.block.ElectronicsBlock;
import net.azisaba.electronics.world.block.state.key.BlockDataKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;
import xyz.acrylicstyle.util.serialization.codec.Codec;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class BaseElectronicsBlockData<O extends BaseElectronicsBlockData<O>> implements CodecSerializable<O>, Named {
    public static final Codec<BaseElectronicsBlockData<?>> CODEC = ExtraCodecs.dispatch(Registries.BLOCK_DATA_TYPE.byNameCodec(), BaseElectronicsBlockData::codec, Function.identity());
    public static final Codec<Map<BlockDataKey<?>, Object>> PROPERTIES_CODEC = CodecBlockStateProperties.INSTANCE;
    private final BlockDataBaseProperties baseProperties;
    private final Map<BlockDataKey<?>, Object> data;

    public BaseElectronicsBlockData(@NotNull BlockDataBaseProperties baseProperties, @NotNull Map<BlockDataKey<?>, Object> data) {
        this.baseProperties = baseProperties;
        this.data = data;
    }

    public final @NotNull BlockDataBaseProperties getBaseProperties() {
        return baseProperties;
    }

    public final @NotNull @UnmodifiableView Map<BlockDataKey<?>, Object> getRawDataCopy() {
        return Map.copyOf(data);
    }

    public final <V> void setData(@NotNull BlockDataKey<V> key, @Nullable V value) {
        data.put(key, value);
    }

    public final <V> @Nullable V removeData(@NotNull BlockDataKey<V> key) {
        return key.getValueType().cast(data.remove(key));
    }

    public final <V> @Nullable V getData(@NotNull BlockDataKey<V> key) {
        return key.getValueType().cast(data.get(key));
    }

    public final <V> V getDataOrDefault(@NotNull BlockDataKey<V> key, @NotNull V defaultValue) {
        return key.getValueType().cast(data.getOrDefault(key, defaultValue));
    }

    public final @NotNull O edit(@NotNull Consumer<O> action) {
        action.accept(getThis());
        return getThis();
    }

    @SuppressWarnings("unchecked")
    protected final @NotNull O getThis() {
        return (O) this;
    }

    public @NotNull ElectronicsBlock getBlock() {
        return Registries.BLOCK.getOrThrow(getBaseProperties().ownerBlockId());
    }

    @Override
    public String toString() {
        return "BaseElectronicsBlockData{" +
                "baseProperties=" + baseProperties +
                ", data=" + data +
                '}';
    }

    /**
     * Returns the name of block state implementation.
     * @return block state impl name (e.g. "simple")
     */
    @Override
    public abstract @NotNull String getName();
}
