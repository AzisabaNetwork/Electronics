package net.azisaba.electronics.binarytag;

import net.azisaba.electronics.Registries;
import net.azisaba.electronics.serialization.codec.ExtraCodecs;
import net.azisaba.electronics.util.CodecSerializable;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

import java.util.function.Function;

public sealed interface Tag extends CodecSerializable<Tag>
        permits BooleanTag, ByteArrayTag, ByteTag, CompoundTag, DoubleTag, FloatTag, IntArrayTag, IntTag, ListTag, LongArrayTag, LongTag, ShortTag, StringTag {
    Codec<Tag> CODEC = ExtraCodecs.dispatch(Registries.TAG_TYPES.byNameCodec(), Tag::codec, Function.identity());

    static void bootstrapRegistry() {
        Registries.TAG_TYPES.register("string", StringTag.CODEC);
        Registries.TAG_TYPES.register("compound", CompoundTag.CODEC);
    }

    @NotNull Tag copy();

    @NotNull net.minecraft.nbt.Tag toNbt();
}
