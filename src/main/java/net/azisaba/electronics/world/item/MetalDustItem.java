package net.azisaba.electronics.world.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("UnstableApiUsage")
public final class MetalDustItem extends ElectronicsItem {
    private final String name;
    private final Material ingot;

    public MetalDustItem(String name, Material ingot) {
        this.name = name;
        this.ingot = ingot;
    }

    @Override
    public @NotNull String getName() {
        return name;
    }

    public Material ingot() {
        return ingot;
    }

    @Override
    public @NotNull ItemStack defaultItemStack() {
        ItemStack item = super.defaultItemStack().withType(Material.PRISMARINE_CRYSTALS);
        item.setData(DataComponentTypes.ITEM_NAME, Component.translatable("item.electronics." + name));
        item.setData(DataComponentTypes.ITEM_MODEL, Key.key("electronics", name));
        return item;
    }
}
