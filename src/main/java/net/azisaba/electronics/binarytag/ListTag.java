package net.azisaba.electronics.binarytag;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;
import xyz.acrylicstyle.util.serialization.codec.Codec;

import java.util.*;

public final class ListTag implements Tag {
    public static final Codec<ListTag> CODEC =
            Codec.<ListTag>builder()
                    .group(Codec.list(Tag.CODEC).fieldOf("map").getter(ListTag::rawCopy))
                    .build(ListTag::new)
                    .named("ListTag");
    private final List<Tag> list;

    public ListTag() {
        this(new ArrayList<>());
    }

    private ListTag(@NotNull List<Tag> list) {
        this.list = list;
    }

    @Contract(pure = true)
    public @NotNull @UnmodifiableView List<Tag> rawCopy() {
        return Collections.unmodifiableList(list);
    }

    public void add(@NotNull Tag value) {
        list.add(value);
    }

    public boolean remove(@NotNull Tag value) {
        return list.remove(value);
    }

    public boolean contains(@NotNull Tag value) {
        return list.contains(value);
    }

    public int size() {
        return list.size();
    }

    @Override
    public @NotNull Codec<ListTag> codec() {
        return CODEC;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof ListTag tag) {
            return list.equals(tag.list);
        }
        return false;
    }

    @Override
    public String toString() {
        return "ListTag(" + list.toString() + ")";
    }

    @Override
    public @NotNull ListTag copy() {
        return new ListTag(rawCopy());
    }

    @Override
    public @NotNull net.minecraft.nbt.Tag toNbt() {
        return new net.minecraft.nbt.ListTag(list.stream().map(Tag::toNbt).toList());
    }
}
