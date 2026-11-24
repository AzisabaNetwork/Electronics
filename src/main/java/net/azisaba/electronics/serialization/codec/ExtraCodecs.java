package net.azisaba.electronics.serialization.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.bukkit.block.BlockFace;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;
import xyz.acrylicstyle.util.serialization.decoder.ByteBufValueDecoder;
import xyz.acrylicstyle.util.serialization.decoder.ValueDecoder;
import xyz.acrylicstyle.util.serialization.encoder.ByteBufValueEncoder;
import xyz.acrylicstyle.util.serialization.encoder.ValueEncoder;

import java.util.function.Function;

public class ExtraCodecs {
    public static final Codec<byte[]> BYTE_ARRAY =
            Codec.of((bytes, encoder) -> {
                encoder.encodeInt(bytes.length);
                for (byte b : bytes) {
                    encoder.encodeByte(b);
                }
            }, (decoder) -> {
                int length = decoder.decodeInt();
                byte[] array = new byte[length];
                for (int i = 0; i < length; i++) {
                    array[i] = decoder.decodeByte();
                }
                return array;
            }, "byte[]");
    public static final Codec<ItemStack> ITEM_STACK = BYTE_ARRAY.xmap(ItemStack::deserializeBytes, ItemStack::serializeAsBytes).named("ItemStack");
    public static final Codec<BlockFace> BLOCK_FACE = ofEnum(BlockFace.class);

    public static <E> byte @NotNull [] encodeToBytes(@NotNull Codec<E> codec, @NotNull E value) {
        ByteBuf buf = Unpooled.buffer();
        ByteBufValueEncoder encoder = new ByteBufValueEncoder(buf);
        codec.encode(value, encoder);
        byte[] array = new byte[buf.writerIndex()];
        buf.readBytes(array);
        return array;
    }

    public static <E> @NotNull E decodeFromBytes(@NotNull Codec<E> codec, byte @NotNull [] data) {
        return codec.decode(new ByteBufValueDecoder(Unpooled.wrappedBuffer(data)));
    }

    public static <E, T> @NotNull Codec<E> dispatch(
            @NotNull Codec<T> keyCodec,
            @NotNull Function<? super E, ? extends T> typeGetter,
            @NotNull Function<? super T, ? extends Codec<? extends E>> codecGetter
    ) {
        return new Codec<>() {
            @Override
            public E decode(@NotNull ValueDecoder decoder) {
                T type = keyCodec.decode(decoder);
                return codecGetter.apply(type).decode(decoder);
            }

            @SuppressWarnings("unchecked")
            @Override
            public void encode(@NotNull E value, @NotNull ValueEncoder encoder) {
                T type = typeGetter.apply(value);
                keyCodec.encode(type, encoder);
                Codec<E> valueCodec = (Codec<E>) codecGetter.apply(type);
                valueCodec.encode(value, encoder);
            }
        };
    }

    public static <E extends Enum<E>> @NotNull Codec<E> ofEnum(@NotNull Class<E> enumClass) {
        return Codec.<E>builder().group(Codec.STRING.fieldOf("name").getter(Enum::name)).build(name -> Enum.valueOf(enumClass, name));
    }
}
