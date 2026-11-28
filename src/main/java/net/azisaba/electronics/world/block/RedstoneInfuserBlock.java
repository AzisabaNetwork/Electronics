package net.azisaba.electronics.world.block;

import net.azisaba.electronics.Registries;
import net.azisaba.electronics.recipe.InfuserInput;
import net.azisaba.electronics.recipe.SingleInputRecipe;
import net.azisaba.electronics.util.RecipeUtils;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
import net.azisaba.electronics.world.item.ElectronicsItems;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;

public final class RedstoneInfuserBlock extends PoweredMultiInputProcessingBlock {
    private final Map<Material, List<InfuserInput>> recipes = new EnumMap<>(Material.class);
    private boolean recipesIndexed;

    public RedstoneInfuserBlock(String name, BlockProperties properties) {
        super(name, properties,
                new ItemStackKey("redstone_input"), new ItemStackKey("input"),
                new ItemStackKey("output"), new IntegerKey("progress"));
    }

    public boolean hasRedstoneInput(ItemStack item) {
        return item != null && item.getType() == Material.REDSTONE && item.getAmount() >= 1;
    }

    @Override
    public int energyInputLimit() {
        return 100;
    }

    @Override
    public int energyCost(@Nullable ItemStack primaryInput, @Nullable ItemStack ingredient) {
        if (!hasRedstoneInput(primaryInput) || ingredient == null) return 0;
        for (InfuserInput recipe : recipes.getOrDefault(ingredient.getType(), List.of())) {
            if (!recipe.choice().test(ingredient)) continue;
            return recipe.energyCost();
        }
        return 0;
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
    protected ItemStack resultFor(ItemStack redstoneInput, ItemStack ingredient) {
        if (!hasRedstoneInput(redstoneInput)) return null;
        return ingredientResult(ingredient);
    }

    public boolean acceptsIngredient(@Nullable ItemStack ingredient) {
        return ingredientResult(ingredient) != null;
    }

    private ItemStack ingredientResult(@Nullable ItemStack ingredient) {
        if (ingredient == null || ingredient.isEmpty()) return null;
        if (!recipesIndexed) {
            indexRecipes();
            recipesIndexed = true;
        }
        for (InfuserInput recipe : recipes.getOrDefault(ingredient.getType(), List.of())) {
            if (!recipe.choice().test(ingredient)) continue;
            return recipe.result();
        }
        return null;
    }

    private void indexRecipes() {
        recipes.clear();
        for (InfuserInput recipe : Registries.REDSTONE_INFUSER_RECIPES.values()) {
            RecipeUtils.getMaterialsFromChoice(recipe.choice())
                    .forEach(material -> addRecipe(material, recipe));
        }
    }

    private void addRecipe(Material material, InfuserInput recipe) {
        recipes.computeIfAbsent(material, ignored -> new ArrayList<>()).add(recipe);
    }

    public static void bootstrap() {
        Registries.REDSTONE_INFUSER_RECIPES.register("red_diamond", SingleInputRecipe.of(Material.DIAMOND, ElectronicsItems.RED_DIAMOND.defaultItemStack()).toInfuserInput(16000));
    }
}
