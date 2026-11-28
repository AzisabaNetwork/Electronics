package net.azisaba.electronics.world.block;

import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;

public final class ElectricFurnaceBlock extends PoweredProcessingBlock {
    private record SmeltingInput(RecipeChoice choice, ItemStack result) {}

    private final Map<Material, List<SmeltingInput>> recipes = new EnumMap<>(Material.class);
    private boolean indexed;
    private int lastIndexTick;

    public ElectricFurnaceBlock(String name, BlockProperties properties) {
        super(name, properties, new ItemStackKey("electric_furnace_input"),
                new ItemStackKey("electric_furnace_output"), new IntegerKey("electric_furnace_progress"), 1200);
    }

    @Override
    public IntUnaryOperator createEnergyInput(World world, RegionFile region, BaseElectronicsBlockData<?> data) {
        var input = super.createEnergyInput(world, region, data);
        return offered -> {
            int used = input.applyAsInt(offered);
            if (used > 0) MachineRunningSound.play(world, data);
            return used;
        };
    }

    @Override
    protected ItemStack resultFor(ItemStack ingredient) {
        if (ingredient == null || ingredient.isEmpty()) return null;
        int tick = Bukkit.getCurrentTick();
        if (!indexed || tick - lastIndexTick >= 200) {
            indexRecipes();
            indexed = true;
            lastIndexTick = tick;
        }

        ItemStack fallback = null;
        for (SmeltingInput recipe : recipes.getOrDefault(ingredient.getType(), List.of())) {
            if (!recipe.choice().test(ingredient)) continue;
            if (recipe.choice() instanceof RecipeChoice.ExactChoice) return recipe.result();
            if (fallback == null) fallback = recipe.result();
        }
        return fallback;
    }

    private void indexRecipes() {
        recipes.clear();
        var iterator = Bukkit.recipeIterator();
        while (iterator.hasNext()) {
            if (!(iterator.next() instanceof FurnaceRecipe furnace)) continue;
            RecipeChoice choice = furnace.getInputChoice();
            SmeltingInput recipe = new SmeltingInput(choice, furnace.getResult());
            if (choice instanceof RecipeChoice.MaterialChoice materials) {
                for (Material material : materials.getChoices()) addRecipe(material, recipe);
            } else if (choice instanceof RecipeChoice.ExactChoice items) {
                for (ItemStack item : items.getChoices()) addRecipe(item.getType(), recipe);
            }
        }
    }

    private void addRecipe(Material material, SmeltingInput recipe) {
        recipes.computeIfAbsent(material, ignored -> new ArrayList<>()).add(recipe);
    }
}
