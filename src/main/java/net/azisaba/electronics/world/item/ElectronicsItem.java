package net.azisaba.electronics.world.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.azisaba.electronics.Identifiers;
import net.azisaba.electronics.util.Named;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

@SuppressWarnings("UnstableApiUsage")
public abstract class ElectronicsItem implements Named {
    public @NotNull InteractResult useOn(@NotNull BlockInteractData data, @NotNull ItemStack itemStack) {
        return InteractResult.PASS;
    }

    public @NotNull InteractResult use(@NotNull Player player, @NotNull ItemStack itemStack) {
        return InteractResult.PASS;
    }

    public @NotNull ItemStack defaultItemStack() {
        ItemStack item = new ItemStack(Material.STICK);
        item.editPersistentDataContainer(pdc -> pdc.set(Identifiers.ITEM_TYPE, PersistentDataType.STRING, getName()));
        item.setData(DataComponentTypes.ITEM_NAME, Component.text(getCapitalizedName()));
        item.setData(DataComponentTypes.ITEM_MODEL, Key.key("electronics", getName().toLowerCase(Locale.ROOT)));
        return item;
    }

    /**
     * Decrement damage value.
     * @param itemStack the item
     * @param delta the amount to decrement
     * @return true if the item is broken
     */
    protected boolean decrementDamage(@NotNull ItemStack itemStack, int delta) {
        Integer maxDamage = itemStack.getData(DataComponentTypes.MAX_DAMAGE);
        if (maxDamage == null) return true;
        int damage = getDamage(itemStack);
        damage += delta;
        if (damage > maxDamage) {
            itemStack.setAmount(0);
            return true;
        }
        setDamage(itemStack, damage);
        return false;
    }

    protected int getDamage(@NotNull ItemStack itemStack) {
        return itemStack.getDataOrDefault(DataComponentTypes.DAMAGE, 0);
    }

    protected void setDamage(@NotNull ItemStack itemStack, int damage) {
        itemStack.setData(DataComponentTypes.DAMAGE, damage);
    }
}
