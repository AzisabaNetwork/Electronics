package net.azisaba.electronics.recipe;

import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.RecipeChoice;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("UnstableApiUsage")
public record MultiInputRecipe(
        @NotNull RecipeChoice primaryInput,
        @NotNull RecipeChoice secondaryInput,
        @NotNull ItemStack result
) {
    public static @NotNull MultiInputRecipe of(@NotNull RecipeChoice primaryInput, @NotNull RecipeChoice secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(primaryInput, secondaryInput, result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull ItemStack primaryInput, @NotNull ItemStack secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(new RecipeChoice.ExactChoice(primaryInput), new RecipeChoice.ExactChoice(secondaryInput), result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull Material primaryInput, @NotNull Material secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(new RecipeChoice.MaterialChoice(primaryInput), new RecipeChoice.MaterialChoice(secondaryInput), result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull ItemStack primaryInput, @NotNull Material material, @NotNull ItemStack result) {
        return new MultiInputRecipe(new RecipeChoice.ExactChoice(primaryInput), new RecipeChoice.MaterialChoice(material), result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull Material primaryInput, @NotNull ItemStack secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(new RecipeChoice.MaterialChoice(primaryInput), new RecipeChoice.ExactChoice(secondaryInput), result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull RegistryKeySet<ItemType> primaryInput, @NotNull RegistryKeySet<ItemType> secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(RecipeChoice.itemType(primaryInput), RecipeChoice.itemType(secondaryInput), result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull RegistryKeySet<ItemType> primaryInput, @NotNull Material secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(RecipeChoice.itemType(primaryInput), new RecipeChoice.MaterialChoice(secondaryInput), result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull Material primaryInput, @NotNull RegistryKeySet<ItemType> secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(new RecipeChoice.MaterialChoice(primaryInput), RecipeChoice.itemType(secondaryInput), result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull RegistryKeySet<ItemType> primaryInput, @NotNull ItemStack secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(RecipeChoice.itemType(primaryInput), new RecipeChoice.ExactChoice(secondaryInput), result);
    }

    public static @NotNull MultiInputRecipe of(@NotNull ItemStack primaryInput, @NotNull RegistryKeySet<ItemType> secondaryInput, @NotNull ItemStack result) {
        return new MultiInputRecipe(new RecipeChoice.ExactChoice(primaryInput), RecipeChoice.itemType(secondaryInput), result);
    }
}
