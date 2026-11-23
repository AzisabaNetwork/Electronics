package net.azisaba.electronics.binarytag;

import net.azisaba.electronics.serialization.codec.CodecMap;
import org.jetbrains.annotations.*;
import xyz.acrylicstyle.util.serialization.codec.Codec;

import java.util.*;
import java.util.function.Function;

public final class CompoundTag implements Tag {
    public static final Codec<CompoundTag> CODEC =
            Codec.<CompoundTag>builder()
                    .group(CodecMap.of(Codec.STRING, Tag.CODEC).fieldOf("map").getter(CompoundTag::rawCopy))
                    .build(CompoundTag::new)
                    .named("CompoundTag");
    private final Map<String, Tag> map;

    public CompoundTag() {
        this(new TreeMap<>());
    }

    private CompoundTag(@NotNull Map<String, Tag> map) {
        this.map = map;
    }

    @Contract(pure = true)
    public @NotNull @UnmodifiableView Map<String, Tag> rawCopy() {
        return Map.copyOf(map);
    }

    public void put(@NotNull String key, @NotNull Tag value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        map.put(key, value);
    }

    public void putString(@NotNull String key, @NotNull String value) {
        put(key, StringTag.of(value));
    }

    public void putInt(@NotNull String key, int value) {
        put(key, IntTag.of(value));
    }

    public void putLong(@NotNull String key, long value) {
        put(key, LongTag.of(value));
    }

    public void putFloat(@NotNull String key, float value) {
        put(key, FloatTag.of(value));
    }

    public void putDouble(@NotNull String key, double value) {
        put(key, DoubleTag.of(value));
    }

    public void putShort(@NotNull String key, short value) {
        put(key, ShortTag.of(value));
    }

    public void putByte(@NotNull String key, byte value) {
        put(key, ByteTag.of(value));
    }

    public void putBoolean(@NotNull String key, boolean value) {
        put(key, BooleanTag.of(value));
    }

    public void putIntArray(@NotNull String key, int @NotNull [] value) {
        put(key, IntArrayTag.of(value));
    }

    public void putByteArray(@NotNull String key, byte @NotNull [] value) {
        put(key, ByteArrayTag.of(value));
    }

    public void putLongArray(@NotNull String key, long @NotNull [] value) {
        put(key, LongArrayTag.of(value));
    }

    public @NotNull Optional<Tag> remove(@NotNull String key) {
        return Optional.ofNullable(map.remove(key));
    }

    public @Nullable Tag removeTag(@NotNull String key) {
        return map.remove(key);
    }

    public @NotNull Optional<Tag> get(@NotNull String key) {
        return Optional.ofNullable(map.get(key));
    }

    public @Nullable Tag getTag(@NotNull String key) {
        return map.get(key);
    }

    public @Nullable String getString(@NotNull String key) {
        return map.get(key) instanceof StringTag(String value) ? value : null;
    }

    public @Nullable Integer getInt(@NotNull String key) {
        return map.get(key) instanceof IntTag(int value) ? value : null;
    }

    public @Nullable Long getLong(@NotNull String key) {
        return map.get(key) instanceof LongTag(long value) ? value : null;
    }

    public @Nullable Short getShort(@NotNull String key) {
        return map.get(key) instanceof ShortTag(short value) ? value : null;
    }

    public @Nullable Byte getByte(@NotNull String key) {
        return map.get(key) instanceof ByteTag(byte value) ? value : null;
    }

    public @Nullable Boolean getBoolean(@NotNull String key) {
        return map.get(key) instanceof BooleanTag(boolean value) ? value : null;
    }

    public int @Nullable [] getIntArray(@NotNull String key) {
        return map.get(key) instanceof IntArrayTag(int[] value) ? value : null;
    }

    public byte @Nullable [] getByteArray(@NotNull String key) {
        return map.get(key) instanceof ByteArrayTag(byte[] value) ? value : null;
    }

    public long @Nullable [] getLongArray(@NotNull String key) {
        return map.get(key) instanceof LongArrayTag(long[] value) ? value : null;
    }

    public int size() {
        return map.size();
    }

    @Override
    public @NotNull Codec<CompoundTag> codec() {
        return CODEC;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof CompoundTag tag) {
            return map.equals(tag.map);
        }
        return false;
    }

    @Override
    public String toString() {
        return "CompoundTag(" + map.toString() + ")";
    }

    @Override
    public @NotNull CompoundTag copy() {
        return new CompoundTag(rawCopy());
    }

    public @NotNull Tag computeIfAbsent(String key, @NotNull Function<String, Tag> function) {
        return map.computeIfAbsent(key, function);
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        net.minecraft.nbt.CompoundTag nbt = new net.minecraft.nbt.CompoundTag();
        for (Map.Entry<String, Tag> entry : map.entrySet()) {
            nbt.put(entry.getKey(), entry.getValue().toNbt());
        }
        return nbt;
    }
}
