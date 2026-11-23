package net.azisaba.electronics.serialization.codec;

import net.azisaba.electronics.world.block.state.key.BlockDataKey;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;
import xyz.acrylicstyle.util.serialization.codec.Encoder;
import xyz.acrylicstyle.util.serialization.decoder.ValueDecoder;
import xyz.acrylicstyle.util.serialization.encoder.ValueEncoder;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class CodecBlockStateProperties extends Codec<Map<BlockDataKey<?>, Object>> {
    public static final CodecBlockStateProperties INSTANCE = new CodecBlockStateProperties();
    private static final Method ENCODE_METHOD;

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
            Object value = entry.getValue();
            BlockDataKey.CODEC.encode(key, valueEncoder);
            try {
                ENCODE_METHOD.invoke(null, key.getValueType().cast(value), valueEncoder);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    static {
        try {
            ENCODE_METHOD = Encoder.class.getMethod("encode", Object.class, ValueEncoder.class);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }
}
