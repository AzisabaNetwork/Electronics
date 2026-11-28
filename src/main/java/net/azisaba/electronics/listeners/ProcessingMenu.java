package net.azisaba.electronics.listeners;

import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.MicrowaveBlock;
import net.azisaba.electronics.world.block.ElectricFurnaceBlock;
import net.azisaba.electronics.world.block.PoweredProcessingBlock;
import net.azisaba.electronics.world.block.MachineUpgrades;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
import net.azisaba.electronics.world.item.ElectronicsItems;
import net.azisaba.electronics.world.item.MachineUpgradeItem;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class ProcessingMenu implements Listener {
    private static final int INPUT_SLOT = 1;
    private static final int OUTPUT_SLOT = 7;
    private static final int START_SLOT = 13;
    private static final int UPGRADES_SLOT = 9;
    private static final int BACK_SLOT = 0;
    private static final int TITLE_UPDATE_INTERVAL = 1;
    private final Plugin plugin;
    private final Set<Session> sessions = new HashSet<>();

    public ProcessingMenu(Plugin plugin) {
        this.plugin = plugin;
    }

    public void open(BlockInteractData interaction) {
        open(interaction, false);
    }

    private void open(BlockInteractData interaction, boolean upgrades) {
        Session session = new Session(interaction, upgrades);
        interaction.player().openInventory(session.inventory);
        if (session.isOpen()) sessions.add(session);
    }

    public void refresh() {
        for (Session session : List.copyOf(sessions)) {
            if (!session.isOpen()) {
                sessions.remove(session);
            } else if (session.activeRegion() == null) {
                session.interaction.player().closeInventory();
            } else {
                session.render();
            }
        }
    }

    public void closeAll() {
        for (Session session : List.copyOf(sessions)) {
            if (session.isOpen()) session.interaction.player().closeInventory();
        }
        sessions.clear();
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof Session session) {
            sessions.remove(session);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder(false) instanceof Session session)) return;
        session.recordInteraction();

        int slot = event.getRawSlot();
        boolean inMachine = slot >= 0 && slot < top.getSize();
        if (!inMachine && !event.isShiftClick() && event.getClick() != ClickType.DOUBLE_CLICK) return;
        event.setCancelled(true);
        RegionFile region = session.activeRegion();
        if (region == null) return;

        if (session.upgrades) {
            if (slot == BACK_SLOT && primaryClick(event)) {
                switchMenu(session, false);
            } else if (changeUpgrade(session, event)) {
                region.markDirty();
                refreshItems(session);
            }
            return;
        }
        if (slot == UPGRADES_SLOT && primaryClick(event)) {
            switchMenu(session, true);
            return;
        }

        if (session.processor == null && slot == START_SLOT && primaryClick(event)) {
            var result = MicrowaveBlock.start(session.interaction.data());
            if (result == MicrowaveBlock.StartResult.STARTED) {
                region.markDirty();
                Location center = session.interaction.location().toCenterLocation();
                center.getWorld().playSound(center, "electronics:microwave.start", SoundCategory.BLOCKS, 0.7f, 1);
            } else {
                event.getWhoClicked().sendActionBar(Component.translatable(switch (result) {
                    case BUSY -> "gui.electronics.microwave.busy";
                    case UNSUPPORTED -> "gui.electronics.microwave.unsupported";
                    case OUTPUT_FULL -> "gui.electronics.microwave.output_full";
                    case STARTED -> throw new IllegalStateException();
                }));
            }
        } else if (slot == OUTPUT_SLOT || slot == INPUT_SLOT) {
            ItemStackKey key = slot == OUTPUT_SLOT ? session.outputKey : session.inputKey;
            if (changeSlot(session, event, key)) region.markDirty();
        } else if (slot >= top.getSize() && event.isShiftClick() && !session.heating()) {
            ItemStack source = normalized(event.getCurrentItem());
            ItemStack input = session.interaction.data().getData(session.inputKey);
            int moved = session.accepts(source) ? insertable(input, source) : 0;
            if (moved > 0) {
                saveStack(session, session.inputKey, source.asQuantity(amount(input) + moved));
                event.setCurrentItem(quantity(source, source.getAmount() - moved));
                region.markDirty();
            }
        }
        refreshItems(session);
    }

    private void switchMenu(Session session, boolean upgrades) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (session.isOpen() && session.activeRegion() != null) {
                open(session.interaction, upgrades);
            }
        });
    }

    private static boolean primaryClick(InventoryClickEvent event) {
        return event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT;
    }

    private enum UpgradeSlot {
        OVERCLOCKER(2, MachineUpgrades.OVERCLOCKERS, MachineUpgrades.MAX_OVERCLOCKERS,
                ElectronicsItems.OVERCLOCKER_UPGRADE),
        AUTOMATIC(6, MachineUpgrades.AUTO_PROCESSING, 1, ElectronicsItems.AUTO_PROCESSING_UPGRADE);

        private final int slot;
        private final IntegerKey key;
        private final int limit;
        private final MachineUpgradeItem item;

        UpgradeSlot(int slot, IntegerKey key, int limit, MachineUpgradeItem item) {
            this.slot = slot;
            this.key = key;
            this.limit = limit;
            this.item = item;
        }

        int count(BaseElectronicsBlockData<?> data) {
            return Math.clamp(data.getDataOrDefault(key, 0), 0, limit);
        }
    }

    private static boolean changeUpgrade(Session session, InventoryClickEvent event) {
        int slot = event.getRawSlot();
        boolean fromPlayer = slot >= session.inventory.getSize() && event.isShiftClick();
        ItemStack source = normalized(fromPlayer ? event.getCurrentItem() : event.getCursor());
        for (UpgradeSlot upgrade : UpgradeSlot.values()) {
            if (session.processor != null && upgrade == UpgradeSlot.AUTOMATIC) continue;
            if (!fromPlayer && slot != upgrade.slot) continue;

            ItemStack template = upgrade.item.defaultItemStack();
            var data = session.interaction.data();
            int installed = upgrade.count(data);
            if (source != null && source.isSimilar(template) && (fromPlayer || primaryClick(event))) {
                int moved = Math.min(upgrade.limit - installed, source.getAmount());
                if (event.getClick() == ClickType.RIGHT) moved = Math.min(moved, 1);
                if (moved <= 0) return false;
                ItemStack remaining = quantity(source, source.getAmount() - moved);
                if (fromPlayer) {
                    event.setCurrentItem(remaining);
                } else {
                    event.getView().setCursor(remaining);
                }
                data.setData(upgrade.key, installed + moved);
                return true;
            }
            if (!fromPlayer && source == null && installed > 0 && (primaryClick(event) || event.isShiftClick())) {
                int remaining;
                if (event.isShiftClick()) {
                    remaining = amount(session.interaction.player().getInventory()
                            .addItem(template.asQuantity(installed)).get(0));
                } else {
                    int taken = event.getClick() == ClickType.RIGHT ? 1 : installed;
                    event.getView().setCursor(template.asQuantity(taken));
                    remaining = installed - taken;
                }
                if (remaining == installed) return false;
                if (remaining == 0) data.removeData(upgrade.key);
                else data.setData(upgrade.key, remaining);
                return true;
            }
        }
        return false;
    }

    private static ItemStack button(Material material, String label) {
        ItemStack item = ItemStack.of(material);
        item.editMeta(meta -> meta.itemName(Component.translatable(label)));
        return item;
    }

    private static boolean changeSlot(Session session, InventoryClickEvent event, ItemStackKey key) {
        var data = session.interaction.data();
        ItemStack stack = data.getData(key);
        if (event.isShiftClick() && stack != null) {
            ItemStack remainder = session.interaction.player().getInventory().addItem(stack.clone()).get(0);
            saveStack(session, key, remainder);
            return !Objects.equals(stack, remainder);
        }
        ClickType click = event.getClick();
        if (click != ClickType.LEFT && click != ClickType.RIGHT) return false;
        ItemStack cursor = normalized(event.getCursor());
        if (cursor == null && stack != null) {
            int taken = click == ClickType.RIGHT ? (stack.getAmount() + 1) / 2 : stack.getAmount();
            event.getView().setCursor(stack.asQuantity(taken));
            saveStack(session, key, quantity(stack, stack.getAmount() - taken));
            return true;
        }
        if (cursor == null) return false;

        if (key == session.outputKey) {
            if (stack == null || !stack.isSimilar(cursor)) return false;
            int taken = Math.min(stack.getAmount(), cursor.getMaxStackSize() - cursor.getAmount());
            if (taken <= 0) return false;
            event.getView().setCursor(cursor.asQuantity(cursor.getAmount() + taken));
            saveStack(session, key, quantity(stack, stack.getAmount() - taken));
        } else if (session.heating() || !session.accepts(cursor)) {
            return false;
        } else if (click == ClickType.LEFT && stack != null && !stack.isSimilar(cursor)
                && cursor.getAmount() <= cursor.getMaxStackSize()) {
            event.getView().setCursor(stack.clone());
            saveStack(session, key, cursor.clone());
        } else {
            int moved = insertable(stack, cursor);
            if (click == ClickType.RIGHT) moved = Math.min(moved, 1);
            if (moved <= 0) return false;
            event.getView().setCursor(quantity(cursor, cursor.getAmount() - moved));
            saveStack(session, key, cursor.asQuantity(amount(stack) + moved));
        }
        return true;
    }

    private static void saveStack(Session session, ItemStackKey key, ItemStack item) {
        if (session.processor != null && key == session.inputKey) {
            session.processor.changeInput(session.interaction.data(), item);
        } else if (key == MicrowaveBlock.INPUT) {
            MicrowaveBlock.changeInput(session.interaction.data(), item);
        } else if (item == null) {
            session.interaction.data().removeData(key);
        } else {
            session.interaction.data().setData(key, item);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder(false) instanceof Session session)) return;
        session.recordInteraction();
        if (event.getRawSlots().stream().noneMatch(slot -> slot < top.getSize())) return;
        if (session.upgrades || session.heating() || session.activeRegion() == null
                || !session.accepts(event.getNewItems().get(INPUT_SLOT))
                || event.getRawSlots().stream().anyMatch(slot -> slot < top.getSize() && slot != INPUT_SLOT)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void saveDrag(InventoryDragEvent event) {
        if (!(event.getView().getTopInventory().getHolder(false) instanceof Session session)) return;
        if (session.upgrades) return;
        ItemStack input = event.getNewItems().get(INPUT_SLOT);
        RegionFile region = session.activeRegion();
        if (input != null && region != null) {
            saveStack(session, session.inputKey, input.clone());
            region.markDirty();
            for (Session viewer : sessions) {
                if (viewer != session && viewer.interaction.data() == session.interaction.data()) viewer.renderItems();
            }
        }
    }

    private void refreshItems(Session changed) {
        for (Session session : sessions) {
            if (session.interaction.data() == changed.interaction.data()) session.renderItems();
        }
    }

    private static ItemStack normalized(ItemStack item) {
        return item == null || item.isEmpty() ? null : item;
    }

    private static int amount(ItemStack item) {
        return item == null ? 0 : item.getAmount();
    }

    private static ItemStack quantity(ItemStack item, int amount) {
        return amount == 0 ? null : item.asQuantity(amount);
    }

    private static int insertable(ItemStack target, ItemStack source) {
        if (source == null || (target != null && !target.isSimilar(source))) return 0;
        return Math.max(0, Math.min(source.getAmount(), source.getMaxStackSize() - amount(target)));
    }

    private static final class Session implements InventoryHolder {
        private final BlockInteractData interaction;
        private final Inventory inventory;
        private final PoweredProcessingBlock processor;
        private final boolean upgrades;
        private final ItemStackKey inputKey;
        private final ItemStackKey outputKey;
        private final MenuTextures.Gauge gauge;
        private int displayedFill;
        private int lastInteractionTick = Bukkit.getCurrentTick();
        private int lastTitleUpdateTick = lastInteractionTick;
        private int displayedOverclockers = -1;
        private int displayedAutomatic = -1;

        private Session(BlockInteractData interaction, boolean upgrades) {
            this.interaction = interaction;
            this.upgrades = upgrades;
            this.processor = interaction.data().getBlock() instanceof PoweredProcessingBlock block ? block : null;
            this.inputKey = processor == null ? MicrowaveBlock.INPUT : processor.inputKey();
            this.outputKey = processor == null ? MicrowaveBlock.OUTPUT : processor.outputKey();
            this.gauge = switch (processor) {
                case null -> MenuTextures.Gauge.MICROWAVE;
                case ElectricFurnaceBlock furnace -> MenuTextures.Gauge.ELECTRIC_FURNACE;
                default -> MenuTextures.Gauge.CRUSHER;
            };
            if (upgrades) {
                inventory = Bukkit.createInventory(this, 9, Component.translatable("gui.electronics.upgrades.title"));
                inventory.setItem(BACK_SLOT, button(Material.ARROW, "gui.electronics.upgrades.back"));
            } else {
                displayedFill = fill();
                inventory = Bukkit.createInventory(this, 18, gauge.title(displayedFill));
                inventory.setItem(UPGRADES_SLOT, button(Material.COMPARATOR, "gui.electronics.upgrades.title"));
                if (processor == null) {
                    inventory.setItem(START_SLOT, MenuTextures.transparentTooltip(Component.translatable("gui.electronics.microwave.start")));
                }
            }
            renderItems();
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }

        private boolean isOpen() {
            Player player = interaction.player();
            return player.isOnline() && player.getOpenInventory().getTopInventory().getHolder(false) == this;
        }

        private RegionFile activeRegion() {
            Location location = interaction.location();
            Location player = interaction.player().getLocation();
            if (player.getWorld() != location.getWorld() || player.distanceSquared(location.toCenterLocation()) > 64
                    || !location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)) return null;
            RegionFile region = interaction.electronics().getRegionIfLoaded(location);
            return region != null && region.getBlockData(location) == interaction.data() ? region : null;
        }

        private boolean heating() {
            return processor == null && interaction.data().getDataOrDefault(MicrowaveBlock.TARGET, 0) > 0;
        }

        private boolean accepts(ItemStack item) {
            return processor == null || processor.acceptsInput(item);
        }

        private int fill() {
            var data = interaction.data();
            if (processor != null) return gauge.fill(processor.progress(data), processor.energyCost());
            int target = data.getDataOrDefault(MicrowaveBlock.TARGET, 0);
            return target == 0 ? 0 : MenuTextures.Gauge.MICROWAVE.fill(data.getDataOrDefault(MicrowaveBlock.PROGRESS, 0), target);
        }

        private void recordInteraction() {
            lastInteractionTick = Bukkit.getCurrentTick();
        }

        private void render() {
            renderItems();
            if (upgrades) return;
            int fill = fill();
            if (fill == displayedFill) return;

            Player player = interaction.player();
            int tick = Bukkit.getCurrentTick();
            // Updating the font title recreates the client screen, which interrupts inventory gestures.
            if (tick - lastTitleUpdateTick < TITLE_UPDATE_INTERVAL
                    || tick - lastInteractionTick < TITLE_UPDATE_INTERVAL
                    || normalized(player.getOpenInventory().getCursor()) != null) return;

            MenuTextures.updateTitle(player, gauge.title(fill));
            displayedFill = fill;
            lastTitleUpdateTick = tick;
        }

        private void renderItems() {
            if (upgrades) {
                displayedOverclockers = renderUpgrade(UpgradeSlot.OVERCLOCKER, displayedOverclockers);
                if (processor == null) displayedAutomatic = renderUpgrade(UpgradeSlot.AUTOMATIC, displayedAutomatic);
                return;
            }
            show(INPUT_SLOT, interaction.data().getData(inputKey));
            show(OUTPUT_SLOT, interaction.data().getData(outputKey));
        }

        private int renderUpgrade(UpgradeSlot upgrade, int previous) {
            int count = upgrade.count(interaction.data());
            if (count != previous) {
                ItemStack display = count == 0
                        ? button(Material.GRAY_STAINED_GLASS_PANE, "item.electronics." + upgrade.item.getName())
                        : upgrade.item.defaultItemStack().asQuantity(count);
                inventory.setItem(upgrade.slot, display);
            }
            return count;
        }

        private void show(int slot, ItemStack item) {
            if (!Objects.equals(normalized(inventory.getItem(slot)), item)) {
                inventory.setItem(slot, item == null ? null : item.clone());
            }
        }
    }
}
