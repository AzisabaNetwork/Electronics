package net.azisaba.electronics.world.block.state.key;

import net.azisaba.electronics.serialization.codec.ExtraCodecs;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public final class ItemStackKey extends BlockDataKey<ItemStack> {
    public static final Codec<ItemStackKey> CODEC =
            Codec.<ItemStackKey>builder()
                    .group(Codec.STRING.fieldOf("name").getter(ItemStackKey::getName))
                    .build(ItemStackKey::new);

    public ItemStackKey(@NotNull String name) {
        super(name);
    }

    @Override
    public @NotNull Codec<ItemStack> valueCodec() {
        return ExtraCodecs.ITEM_STACK;
    }

    @Override
    public @NotNull Class<ItemStack> getValueType() {
        return ItemStack.class;
    }

    @Override
    public @NotNull Codec<? extends BlockDataKey<ItemStack>> codec() {
        return CODEC;
    }

    @Override
    public @NotNull String toString() {
        return "ItemStackKey";
    }
}
