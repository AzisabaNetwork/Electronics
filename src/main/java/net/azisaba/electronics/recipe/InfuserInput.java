package net.azisaba.electronics.recipe;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;

public record InfuserInput(RecipeChoice choice, ItemStack result, int energyCost) {}
