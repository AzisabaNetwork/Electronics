package net.azisaba.electronics;

import net.azisaba.electronics.world.item.ElectronicsItem;
import net.azisaba.electronics.world.item.ElectronicsItems;
import net.azisaba.electronics.world.item.MetalDustItem;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.BlastingRecipe;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Keyed;
import org.bukkit.inventory.Recipe;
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
        registerExact(ElectronicsItems.ADVANCED_ENERGY_CUBE_UPGRADE_KIT, new String[]{"RGR", "CDC", "RGR"}, Map.of(
                'R', ItemStack.of(Material.IRON_BLOCK), 'G', ItemStack.of(Material.GOLD_BLOCK),
                'C', ItemStack.of(Material.COPPER_BLOCK), 'D', ElectronicsItems.RED_DIAMOND.defaultItemStack()));
        register(ElectronicsItems.VOID_LIQUID_PUMP, new String[]{"IPI", "RHB", "ICI"}, Map.of(
                'I', Material.IRON_INGOT, 'P', Material.PISTON, 'R', Material.REDSTONE,
                'H', Material.HOPPER, 'B', Material.BUCKET, 'C', Material.IRON_CHAIN));
        register(ElectronicsItems.CRUSHER, new String[]{"IRI", "PGP", "ICI"}, Map.of(
                'I', Material.IRON_INGOT, 'R', Material.REDSTONE, 'P', Material.PISTON,
                'G', Material.GRINDSTONE, 'C', Material.COPPER_INGOT));
        register(ElectronicsItems.REDSTONE_INFUSER, new String[]{"CRC", "RLR", "CRC"}, Map.of(
                'L', Material.LAVA_BUCKET, 'R', Material.REDSTONE_BLOCK, 'C', Material.COPPER_BLOCK));
        registerSmelting(ElectronicsItems.IRON_DUST);
        registerSmelting(ElectronicsItems.COPPER_DUST);
        registerSmelting(ElectronicsItems.GOLD_DUST);
        register(ElectronicsItems.ELECTRIC_FURNACE, new String[]{"IRI", "CFC", "ICI"}, Map.of(
                'I', Material.IRON_INGOT, 'R', Material.REDSTONE,
                'C', Material.COPPER_INGOT, 'F', Material.FURNACE));
        register(ElectronicsItems.OVERCLOCKER_UPGRADE, new String[]{" C ", "RTR", " C "}, Map.of(
                'C', Material.COPPER_INGOT, 'R', Material.REDSTONE, 'T', Material.REPEATER));
        register(ElectronicsItems.AUTO_PROCESSING_UPGRADE, new String[]{" I ", "RDR", " C "}, Map.of(
                'I', Material.IRON_INGOT, 'R', Material.REDSTONE, 'D', Material.DISPENSER, 'C', Material.COMPARATOR));
    }

    private void register(ElectronicsItem result, String[] shape, Map<Character, Material> ingredients) {
        NamespacedKey key = new NamespacedKey(plugin, result.getName());
        ShapedRecipe recipe = new ShapedRecipe(key, result.defaultItemStack());
        recipe.shape(shape);
        ingredients.forEach(recipe::setIngredient);
        registerRecipe(recipe);
    }

    private void registerExact(ElectronicsItem result, String[] shape, Map<Character, ItemStack> ingredients) {
        NamespacedKey key = new NamespacedKey(plugin, result.getName());
        ShapedRecipe recipe = new ShapedRecipe(key, result.defaultItemStack());
        recipe.shape(shape);
        ingredients.forEach(recipe::setIngredient);
        registerRecipe(recipe);
    }

    private void registerSmelting(MetalDustItem dust) {
        var ingredient = new RecipeChoice.ExactChoice(dust.defaultItemStack());
        registerRecipe(new FurnaceRecipe(new NamespacedKey(plugin, dust.getName() + "_smelting"),
                ItemStack.of(dust.ingot()), ingredient, 0.1f, 200));
        registerRecipe(new BlastingRecipe(new NamespacedKey(plugin, dust.getName() + "_blasting"),
                ItemStack.of(dust.ingot()), ingredient, 0.1f, 100));
    }

    private <R extends Recipe & Keyed> void registerRecipe(R recipe) {
        NamespacedKey key = recipe.getKey();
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
