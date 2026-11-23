package net.azisaba.electronics.serialization.codec;

import net.azisaba.electronics.world.block.state.key.BlockDataKey;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;
import xyz.acrylicstyle.util.serialization.decoder.ValueDecoder;
import xyz.acrylicstyle.util.serialization.encoder.ValueEncoder;

import java.util.HashMap;
import java.util.Map;

public class CodecBlockStateProperties extends Codec<Map<BlockDataKey<?>, Object>> {
    public static final CodecBlockStateProperties INSTANCE = new CodecBlockStateProperties();

    @Override
    public Map<BlockDataKey<?>, Object> decode(@NotNull ValueDecoder valueDecoder) {
        int size = valueDecoder.decodeInt();
        Map<BlockDataKey<?>, Object> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            BlockDataKey<?> key = BlockDataKey.CODEC.decode(valueDecoder);
            Object value = key.valueCodec().decode(valueDecoder);
            map.put(key, value);
        }
        return map;
    }

    @Override
    public void encode(@NonNull Map<BlockDataKey<?>, Object> blockStateKeyMap, @NotNull ValueEncoder valueEncoder) {
        valueEncoder.encodeInt(blockStateKeyMap.size());
        for (Map.Entry<BlockDataKey<?>, Object> entry : blockStateKeyMap.entrySet()) {
            BlockDataKey<?> key = entry.getKey();
            BlockDataKey.CODEC.encode(key, valueEncoder);
            encodeValue(key, entry.getValue(), valueEncoder);
        }
    }

    private static <V> void encodeValue(BlockDataKey<V> key, Object value, ValueEncoder encoder) {
        key.valueCodec().encode(key.getValueType().cast(value), encoder);
    }
}
