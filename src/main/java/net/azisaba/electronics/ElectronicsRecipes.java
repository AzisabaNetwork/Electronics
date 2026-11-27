package net.azisaba.electronics;

import net.azisaba.electronics.world.item.ElectronicsItem;
import net.azisaba.electronics.world.item.ElectronicsItems;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class ElectronicsRecipes {
    private final JavaPlugin plugin;
    private final Set<NamespacedKey> registered = new HashSet<>();

    ElectronicsRecipes(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    void register() {
        register(ElectronicsItems.GENERATOR, new String[]{"IRI", "CFC", "IRI"}, Map.of(
                'I', Material.IRON_INGOT, 'R', Material.REDSTONE,
                'C', Material.COPPER_INGOT, 'F', Material.FURNACE));
        register(ElectronicsItems.WRENCH, new String[]{"I I", " I ", " S "}, Map.of(
                'I', Material.IRON_INGOT, 'S', Material.STICK));
        register(ElectronicsItems.MICROWAVE, new String[]{"IRI", "GSG", "IRI"}, Map.of(
                'I', Material.IRON_INGOT, 'R', Material.REDSTONE,
                'G', Material.GLASS_PANE, 'S', Material.SMOKER));
        register(ElectronicsItems.BASIC_ENERGY_CUBE, new String[]{"CRC", "GAG", "CRC"}, Map.of(
                'C', Material.COPPER_INGOT, 'R', Material.REDSTONE_BLOCK,
                'G', Material.GLASS, 'A', Material.GOLD_INGOT));
        register(ElectronicsItems.VOID_LIQUID_PUMP, new String[]{"IPI", "RHB", "ICI"}, Map.of(
                'I', Material.IRON_INGOT, 'P', Material.PISTON, 'R', Material.REDSTONE,
                'H', Material.HOPPER, 'B', Material.BUCKET, 'C', Material.IRON_CHAIN));
    }

    private void register(ElectronicsItem result, String[] shape, Map<Character, Material> ingredients) {
        NamespacedKey key = new NamespacedKey(plugin, result.getName());
        ShapedRecipe recipe = new ShapedRecipe(key, result.defaultItemStack());
        recipe.shape(shape);
        ingredients.forEach(recipe::setIngredient);
        if (plugin.getServer().addRecipe(recipe)) {
            registered.add(key);
        } else {
            plugin.getSLF4JLogger().warn("Could not register recipe {}", key);
        }
    }

    void unregister() {
        registered.forEach(plugin.getServer()::removeRecipe);
        registered.clear();
    }
}
