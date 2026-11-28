package net.azisaba.electronics.listeners;

import net.azisaba.electronics.Registries;
import net.azisaba.electronics.recipe.InfuserInput;
import net.azisaba.electronics.util.RecipeUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.CraftingRecipe;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public final class RecipeMenu implements Listener {
    private static final int PAGE_SIZE = 45;
    private static final int PREVIOUS_SLOT = 45;
    private static final int NEXT_SLOT = 53;
    private static final int PAGE_SLOT = 49;
    private static final int BACK_SLOT = 18;
    private static final int RESULT_SLOT = 15;
    private final Plugin plugin;

    public RecipeMenu(Plugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, boolean electronicsOnly) {
        List<Entry> recipes = new ArrayList<>();
        Bukkit.recipeIterator().forEachRemaining(recipe -> {
            if ((recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe)
                    && recipe instanceof CraftingRecipe crafting && !crafting.getResult().isEmpty()
                    && (!electronicsOnly || crafting.getKey().getNamespace().equals("electronics"))) {
                String id = crafting.getKey().toString();
                recipes.add(new Entry(id, crafting.getResult(), Component.text(id), page -> new Detail(page, crafting)));
            }
        });
        for (String key : Registries.REDSTONE_INFUSER_RECIPES.keySet()) {
            InfuserInput recipe = Registries.REDSTONE_INFUSER_RECIPES.getOrThrow(key);
            if (recipe.result().isEmpty()) continue;

            String id = "electronics:redstone_infuser/" + key;
            Component hint = label("infuser").append(Component.text(" · " + id));
            recipes.add(new Entry(id, recipe.result(), hint, page -> new Detail(page, recipe, hint)));
        }
        recipes.sort(Comparator.comparing(Entry::id));
        player.openInventory(new Page(List.copyOf(recipes), 0).getInventory());
    }

    public void closeAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getOpenInventory().getTopInventory().getHolder(false) instanceof Screen) {
                player.closeInventory();
            }
        }
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder(false) instanceof Screen screen)) return;
        int slot = event.getRawSlot();
        if (slot < 0 || slot >= top.getSize()) {
            if (event.isShiftClick() || event.getClick() == ClickType.DOUBLE_CLICK) event.setCancelled(true);
            return;
        }
        event.setCancelled(true);
        if (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.RIGHT) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        if (screen instanceof Page page) {
            int recipeIndex = page.number * PAGE_SIZE + slot;
            if (slot < PAGE_SIZE && recipeIndex < page.recipes.size()) {
                navigate(player, page, () -> page.recipes.get(recipeIndex).detail().apply(page));
            } else if (slot == PREVIOUS_SLOT && page.number > 0) {
                navigate(player, page, () -> new Page(page.recipes, page.number - 1));
            } else if (slot == NEXT_SLOT && page.number + 1 < page.totalPages()) {
                navigate(player, page, () -> new Page(page.recipes, page.number + 1));
            }
        } else if (screen instanceof Detail detail) {
            if (slot == detail.backSlot) {
                navigate(player, detail, () -> detail.page);
            } else {
                detail.cycleIngredient(slot);
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (top.getHolder(false) instanceof Screen
                && event.getRawSlots().stream().anyMatch(slot -> slot < top.getSize())) {
            event.setCancelled(true);
        }
    }

    private void navigate(Player player, Screen current, Supplier<Screen> destination) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline() && player.getOpenInventory().getTopInventory().getHolder(false) == current) {
                player.openInventory(destination.get().getInventory());
            }
        });
    }

    private static Component label(String key, Component... args) {
        return Component.translatable("gui.electronics.recipe." + key, args);
    }

    private static ItemStack icon(Material material, Component name) {
        ItemStack item = ItemStack.of(material);
        item.editMeta(meta -> meta.itemName(name));
        return item;
    }

    private static ItemStack withHint(ItemStack item, Component hint) {
        ItemStack display = item.clone();
        display.editMeta(meta -> {
            List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
            lore.add(hint.color(NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
            meta.lore(lore);
        });
        return display;
    }

    private abstract static class Screen implements InventoryHolder {
        final Inventory inventory;

        Screen(int size, Component title) {
            inventory = Bukkit.createInventory(this, size, title);
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }
    }

    private record Entry(String id, ItemStack result, Component hint, Function<Page, Detail> detail) {}

    private static final class Page extends Screen {
        private final List<Entry> recipes;
        private final int number;

        Page(List<Entry> recipes, int number) {
            super(54, label("list"));
            this.recipes = recipes;
            this.number = number;
            int first = number * PAGE_SIZE;
            for (int i = first; i < Math.min(first + PAGE_SIZE, recipes.size()); i++) {
                Entry recipe = recipes.get(i);
                inventory.setItem(i - first, withHint(recipe.result(), recipe.hint()));
            }
            if (number > 0) inventory.setItem(PREVIOUS_SLOT, icon(Material.ARROW, label("previous")));
            if (number + 1 < totalPages()) inventory.setItem(NEXT_SLOT, icon(Material.ARROW, label("next")));
            inventory.setItem(PAGE_SLOT, icon(Material.BOOK, recipes.isEmpty() ? label("empty")
                    : label("page", Component.text(number + 1), Component.text(totalPages()))));
        }

        private int totalPages() {
            return Math.max(1, Math.ceilDiv(recipes.size(), PAGE_SIZE));
        }
    }

    private static final class Detail extends Screen {
        private final Page page;
        private final int backSlot;
        private final Map<Integer, List<ItemStack>> ingredients = new HashMap<>();
        private final Map<Integer, Integer> shownAlternatives = new HashMap<>();

        Detail(Page page, CraftingRecipe recipe) {
            super(27, label(recipe instanceof ShapedRecipe ? "shaped" : "shapeless"));
            this.page = page;
            this.backSlot = BACK_SLOT;
            if (recipe instanceof ShapedRecipe shaped) {
                String[] shape = shaped.getShape();
                Map<Character, RecipeChoice> choices = shaped.getChoiceMap();
                for (int row = 0; row < shape.length; row++) {
                    for (int column = 0; column < shape[row].length(); column++) {
                        addIngredient(row * 9 + column + 1, choices.get(shape[row].charAt(column)));
                    }
                }
            } else if (recipe instanceof ShapelessRecipe shapeless) {
                List<RecipeChoice> choices = shapeless.getChoiceList();
                for (int i = 0; i < choices.size(); i++) {
                    addIngredient(i / 3 * 9 + i % 3 + 1, choices.get(i));
                }
            }
            inventory.setItem(RESULT_SLOT, withHint(recipe.getResult(), Component.text(recipe.getKey().toString())));
            inventory.setItem(backSlot, icon(Material.ARROW, label("back")));
        }

        Detail(Page page, InfuserInput recipe, Component hint) {
            super(ProcessingMenu.PROCESSING_SIZE, MenuTextures.Gauge.REDSTONE_INFUSER.title(0));
            this.page = page;
            this.backSlot = ProcessingMenu.UPGRADES_SLOT;
            inventory.setItem(ProcessingMenu.INPUT_SLOT, ItemStack.of(Material.REDSTONE));
            addIngredient(RedstoneInfuserMenu.INGREDIENT_SLOT, recipe.choice());
            inventory.setItem(ProcessingMenu.OUTPUT_SLOT, withHint(recipe.result(), hint));
            inventory.setItem(backSlot, icon(Material.ARROW, label("back")));
        }

        private void addIngredient(int slot, RecipeChoice choice) {
            List<ItemStack> options = switch (choice) {
                case RecipeChoice.MaterialChoice materials -> materials.getChoices().stream()
                        .map(material -> ItemStack.of(material)).toList();
                case RecipeChoice.ExactChoice exact -> exact.getChoices().stream()
                        .map(ItemStack::asOne).toList();
                case RecipeChoice.ItemTypeChoice types -> RecipeUtils.getMaterialsFromChoice(types).stream()
                        .sorted().map(ItemStack::of).toList();
                case null, default -> List.of();
            };
            if (options.isEmpty()) return;
            ingredients.put(slot, options);
            showIngredient(slot, options, 0);
        }

        private void cycleIngredient(int slot) {
            List<ItemStack> options = ingredients.get(slot);
            if (options != null && options.size() > 1) {
                showIngredient(slot, options, (shownAlternatives.getOrDefault(slot, 0) + 1) % options.size());
            }
        }

        private void showIngredient(int slot, List<ItemStack> options, int index) {
            shownAlternatives.put(slot, index);
            ItemStack item = options.get(index);
            inventory.setItem(slot, options.size() == 1 ? item.clone() : withHint(item,
                    label("alternate", Component.text(index + 1), Component.text(options.size()))));
        }
    }
}
