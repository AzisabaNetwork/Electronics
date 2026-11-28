package net.azisaba.electronics.recipe;

import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.RecipeChoice;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("UnstableApiUsage")
public record SingleInputRecipe(
        @NotNull RecipeChoice input,
        @NotNull ItemStack result
) {
    public static @NotNull SingleInputRecipe of(@NotNull RecipeChoice primaryInput, @NotNull ItemStack result) {
        return new SingleInputRecipe(primaryInput, result);
    }

    public static @NotNull SingleInputRecipe of(@NotNull ItemStack primaryInput, @NotNull ItemStack result) {
        return new SingleInputRecipe(new RecipeChoice.ExactChoice(primaryInput), result);
    }

    public static @NotNull SingleInputRecipe of(@NotNull Material primaryInput, @NotNull ItemStack result) {
        return new SingleInputRecipe(new RecipeChoice.MaterialChoice(primaryInput), result);
    }

    public static @NotNull SingleInputRecipe of(@NotNull RegistryKeySet<ItemType> primaryInput, @NotNull ItemStack result) {
        return new SingleInputRecipe(RecipeChoice.itemType(primaryInput), result);
    }

    public @NotNull InfuserInput toInfuserInput(int energyCost) {
        return new InfuserInput(input, result, energyCost);
    }
}
