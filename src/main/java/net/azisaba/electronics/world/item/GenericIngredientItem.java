package net.azisaba.electronics.world.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("UnstableApiUsage")
public final class GenericIngredientItem extends ElectronicsItem {
    private final String name;
    private final Material material;

    public GenericIngredientItem(@NotNull String name, @NotNull Material material) {
        this.name = name;
        this.material = material;
    }

    @Override
    public @NotNull String getName() {
        return name;
    }

    public Material material() {
        return material;
    }

    @Override
    public @NotNull ItemStack defaultItemStack() {
        ItemStack item = super.defaultItemStack().withType(material());
        item.setData(DataComponentTypes.ITEM_NAME, Component.translatable("item.electronics." + name));
        item.setData(DataComponentTypes.ITEM_MODEL, Key.key("electronics", name));
        return item;
    }
}
