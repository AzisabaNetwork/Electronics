package net.azisaba.electronics.listeners;

import net.azisaba.electronics.world.block.RedstoneInfuserBlock;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
import org.bukkit.inventory.ItemStack;

record RedstoneInfuserMenu(RedstoneInfuserBlock block) {
    static final int INGREDIENT_SLOT = 2;

    ItemStackKey ingredientKey() {
        return block.secondaryInputKey();
    }

    boolean accepts(ItemStackKey key, ItemStack item) {
        if (key == block.primaryInputKey()) return block.hasRedstoneInput(item);
        return key == ingredientKey() && block.acceptsIngredient(item);
    }
}
