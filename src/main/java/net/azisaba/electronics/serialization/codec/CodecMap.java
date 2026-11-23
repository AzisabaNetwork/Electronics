package net.azisaba.electronics.serialization.codec;

import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;
import xyz.acrylicstyle.util.serialization.decoder.ValueDecoder;
import xyz.acrylicstyle.util.serialization.encoder.ValueEncoder;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class CodecMap<K, V> extends Codec<Map<K, V>> {
    private final Function<Integer, Map<K, V>> constructor;
    private final Codec<K> keyCodec;
    private final Codec<V> valueCodec;

    public CodecMap(@NotNull Function<Integer, Map<K, V>> constructor, @NotNull Codec<K> keyCodec, @NotNull Codec<V> valueCodec) {
        this.constructor = constructor;
        this.keyCodec = keyCodec;
        this.valueCodec = valueCodec;
    }

    public static <K, V> @NotNull CodecMap<K, V> of(@NotNull Function<Integer, Map<K, V>> constructor, @NotNull Codec<K> keyCodec, @NotNull Codec<V> valueCodec) {
        return new CodecMap<>(constructor, keyCodec, valueCodec);
    }

    public static <K, V> @NotNull CodecMap<K, V> of(@NotNull Codec<K> keyCodec, @NotNull Codec<V> valueCodec) {
        return of(HashMap::new, keyCodec, valueCodec);
    }

    @Override
    public Map<K, V> decode(@NotNull ValueDecoder valueDecoder) {
        int size = valueDecoder.decodeInt();
        Map<K, V> map = constructor.apply(size);
        for (int i = 0; i < size; i++) {
            K key = keyCodec.decode(valueDecoder);
            V value = valueCodec.decode(valueDecoder);
            map.put(key, value);
        }
        return map;
    }

    @Override
    public void encode(@NonNull Map<K, V> kvMap, @NotNull ValueEncoder valueEncoder) {
        valueEncoder.encodeInt(kvMap.size());
        for (Map.Entry<K, V> entry : kvMap.entrySet()) {
            keyCodec.encode(entry.getKey(), valueEncoder);
            valueCodec.encode(entry.getValue(), valueEncoder);
        }
    }
}
