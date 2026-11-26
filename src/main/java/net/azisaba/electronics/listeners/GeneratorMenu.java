package net.azisaba.electronics.listeners;

import com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent;
import net.azisaba.electronics.Electronics;
import net.azisaba.electronics.Identifiers;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.GeneratorBlock;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.view.FurnaceView;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@SuppressWarnings("UnstableApiUsage")
public final class GeneratorMenu implements Listener {
    private static final int FUEL_SLOT = 1;
    private static final int STATUS_SLOT = 2;
    private static final double MAX_DISTANCE_SQUARED = 64;

    private final Electronics electronics;
    private final Map<InventoryView, Session> sessions = new IdentityHashMap<>();

    public GeneratorMenu(Electronics electronics) {
        this.electronics = electronics;
    }

    public void open(BlockInteractData interaction) {
        var blockData = interaction.data();
        int fill = MenuTextures.Gauge.GENERATOR.fill(
                blockData.getDataOrDefault(GeneratorBlock.STORED_ENERGY, 0), GeneratorBlock.MAX_STORED_ENERGY);
        FurnaceView view = MenuType.FURNACE.builder()
                .title(MenuTextures.Gauge.GENERATOR.title(fill))
                .checkReachable(false)
                .build(interaction.player());
        Session session = new Session(view, interaction.location().toCenterLocation(), blockData, fill);
        session.render();
        sessions.put(view, session);
        view.open();
        if (interaction.player().getOpenInventory() != view) {
            sessions.remove(view);
        }
    }

    public void refresh() {
        for (Session session : List.copyOf(sessions.values())) {
            if (session.view().getPlayer().getOpenInventory() != session.view()) {
                sessions.remove(session.view());
            } else if (activeRegion(session) == null) {
                session.view().close();
            } else {
                session.render();
            }
        }
    }

    public void closeAll() {
        for (InventoryView view : List.copyOf(sessions.keySet())) {
            if (view.getPlayer().getOpenInventory() == view) {
                view.close();
            }
        }
        sessions.clear();
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        sessions.remove(event.getView());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRecipeBookClick(PlayerRecipeBookClickEvent event) {
        // Recipe placement can move the furnace's display items without an inventory click.
        if (sessions.containsKey(event.getPlayer().getOpenInventory())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (sessions.containsKey(event.getView())
                && event.getRawSlots().stream().anyMatch(slot -> slot < event.getView().getTopInventory().getSize())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        Session session = sessions.get(event.getView());
        if (session == null) return;

        int slot = event.getRawSlot();
        boolean top = slot >= 0 && slot < session.view().getTopInventory().getSize();
        if (!top && !event.isShiftClick() && event.getClick() != ClickType.DOUBLE_CLICK) return;
        event.setCancelled(true);

        RegionFile region = activeRegion(session);
        if (region == null) return;
        ItemStack fuel = session.blockData().getData(GeneratorBlock.FUEL);
        ItemStack updated;
        if (slot == FUEL_SLOT) {
            updated = event.isShiftClick()
                    ? takeFuelToInventory((Player) event.getWhoClicked(), fuel)
                    : clickFuel(session.view(), event.getClick(), fuel);
        } else if (!top && slot >= 0 && event.isShiftClick()) {
            ItemStack source = event.getCurrentItem();
            int count = insertable(fuel, source);
            if (count == 0) return;
            updated = stackOf(source, amount(fuel) + count);
            event.setCurrentItem(stackOf(source, amount(source) - count));
        } else {
            return;
        }

        if (Objects.equals(fuel, updated)) return;
        // Each view displays a copy. The block data owns the fuel stack.
        if (updated == null) {
            session.blockData().removeData(GeneratorBlock.FUEL);
        } else {
            session.blockData().setData(GeneratorBlock.FUEL, updated);
        }
        region.markDirty();
        for (Session viewer : sessions.values()) {
            if (viewer.blockData() == session.blockData()) {
                viewer.render();
            }
        }
    }

    private RegionFile activeRegion(Session session) {
        Location center = session.center();
        Location playerLocation = session.view().getPlayer().getLocation();
        if (playerLocation.getWorld() != center.getWorld()
                || playerLocation.distanceSquared(center) > MAX_DISTANCE_SQUARED
                || !center.getWorld().isChunkLoaded(center.getBlockX() >> 4, center.getBlockZ() >> 4)) {
            return null;
        }
        RegionFile region = electronics.getRegionIfLoaded(center);
        return region != null && region.getBlockData(center) == session.blockData() ? region : null;
    }

    private static ItemStack clickFuel(FurnaceView view, ClickType click, ItemStack fuel) {
        if (click != ClickType.LEFT && click != ClickType.RIGHT) return fuel;
        ItemStack cursor = view.getCursor();
        if (amount(cursor) == 0) {
            int count = click == ClickType.RIGHT ? (amount(fuel) + 1) / 2 : amount(fuel);
            view.setCursor(stackOf(fuel, count));
            return stackOf(fuel, amount(fuel) - count);
        }
        int count = insertable(fuel, cursor);
        if (count > 0) {
            if (click == ClickType.RIGHT) count = 1;
            view.setCursor(stackOf(cursor, amount(cursor) - count));
            return stackOf(cursor, amount(fuel) + count);
        }
        if (click == ClickType.LEFT && cursor.getType().isFuel() && !cursor.isSimilar(fuel)) {
            view.setCursor(stackOf(fuel, amount(fuel)));
            return cursor.clone();
        }
        return fuel;
    }

    private static ItemStack takeFuelToInventory(Player player, ItemStack fuel) {
        if (amount(fuel) == 0) return fuel;
        return player.getInventory().addItem(fuel.clone()).get(0);
    }

    private static int insertable(ItemStack fuel, ItemStack source) {
        if (amount(source) == 0 || !source.getType().isFuel()
                || (amount(fuel) > 0 && !source.isSimilar(fuel))) {
            return 0;
        }
        return Math.clamp(source.getMaxStackSize() - amount(fuel), 0, amount(source));
    }

    private static int amount(ItemStack stack) {
        return stack == null || stack.isEmpty() ? 0 : stack.getAmount();
    }

    private static ItemStack stackOf(ItemStack stack, int count) {
        return count <= 0 ? null : stack.asQuantity(count);
    }

    private static final class Session {
        private final FurnaceView view;
        private final Location center;
        private final BaseElectronicsBlockData<?> blockData;
        private int displayedFill;

        Session(FurnaceView view, Location center, BaseElectronicsBlockData<?> blockData, int displayedFill) {
            this.view = view;
            this.center = center;
            this.blockData = blockData;
            this.displayedFill = displayedFill;
        }

        FurnaceView view() {
            return view;
        }

        Location center() {
            return center;
        }

        BaseElectronicsBlockData<?> blockData() {
            return blockData;
        }

        void render() {
            int duration = Math.clamp(blockData.getDataOrDefault(GeneratorBlock.TOTAL_BURN_TIME, 1), 1, Short.MAX_VALUE);
            int remaining = Math.clamp(blockData.getDataOrDefault(GeneratorBlock.BURN_TIME, 0), 0, duration);
            int energy = Math.clamp(blockData.getDataOrDefault(GeneratorBlock.STORED_ENERGY, 0), 0, GeneratorBlock.MAX_STORED_ENERGY);
            view.setBurnTime(remaining, duration);

            ItemStack fuel = blockData.getData(GeneratorBlock.FUEL);
            ItemStack shownFuel = view.getItem(FUEL_SLOT);
            if (amount(fuel) != amount(shownFuel) || (amount(fuel) > 0 && !Objects.requireNonNull(fuel).isSimilar(shownFuel))) {
                view.setItem(FUEL_SLOT, stackOf(fuel, amount(fuel)));
            }

            Component label = Component.text("蓄電量 " + energy + " / " + GeneratorBlock.MAX_STORED_ENERGY + " " + Identifiers.ENERGY_UNIT);
            ItemStack status = view.getItem(STATUS_SLOT);
            if (status == null || !status.hasItemMeta() || !label.equals(status.getItemMeta().itemName())) {
                view.setItem(STATUS_SLOT, MenuTextures.transparentTooltip(label));
            }

            int fill = MenuTextures.Gauge.GENERATOR.fill(energy, GeneratorBlock.MAX_STORED_ENERGY);
            if (fill != displayedFill) {
                MenuTextures.updateTitle((Player) view.getPlayer(), MenuTextures.Gauge.GENERATOR.title(fill));
                displayedFill = fill;
            }
        }
    }
}
