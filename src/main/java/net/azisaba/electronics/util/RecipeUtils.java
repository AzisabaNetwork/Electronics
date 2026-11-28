package net.azisaba.electronics.util;

import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.RecipeChoice;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("UnstableApiUsage")
public class RecipeUtils {
    public static @NotNull Set<Material> getMaterialsFromChoice(@NotNull RecipeChoice choice) {
        return switch (choice) {
            case RecipeChoice.ExactChoice exactChoice -> exactChoice.getChoices().stream().map(ItemStack::getType).collect(Collectors.toSet());
            case RecipeChoice.MaterialChoice materialChoice -> new HashSet<>(materialChoice.getChoices());
            case RecipeChoice.ItemTypeChoice itemTypeChoice -> itemTypeChoice.itemTypes()
                    .resolve(Registry.ITEM)
                    .stream()
                    .map(ItemType::key)
                    .map(Registry.MATERIAL::get)
                    .collect(Collectors.toSet());
            default -> Set.of();
        };
    }
}
