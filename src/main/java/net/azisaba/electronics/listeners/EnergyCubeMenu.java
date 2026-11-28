package net.azisaba.electronics.listeners;

import net.azisaba.electronics.Identifiers;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.EnergyCubeBlock;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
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
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class EnergyCubeMenu implements Listener {
    private static final int CHARGING_SLOT = 4;
    private static final int GAUGE_TOOLTIP_SLOT = 7;
    private static final double MAX_DISTANCE_SQUARED = 64;
    private final Set<Session> sessions = new HashSet<>();

    public void open(BlockInteractData interaction) {
        Session session = new Session(interaction);
        interaction.player().openInventory(session.inventory);
        if (session.isOpen()) {
            sessions.add(session);
        }
    }

    public void refresh() {
        for (Session session : List.copyOf(sessions)) {
            if (!session.isOpen()) {
                sessions.remove(session);
                session.returnChargingItem();
            } else if (session.isInRange()) {
                session.render();
            } else {
                session.interaction.player().closeInventory();
            }
        }
    }

    public void closeAll() {
        for (Session session : List.copyOf(sessions)) {
            if (session.isOpen()) {
                session.interaction.player().closeInventory();
            }
            session.returnChargingItem();
        }
        sessions.clear();
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof Session session) {
            sessions.remove(session);
            session.returnChargingItem();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        int slot = event.getRawSlot();
        if (!(top.getHolder(false) instanceof Session)) return;

        if (event.getClick() == ClickType.DOUBLE_CLICK || (slot >= 0 && slot < top.getSize() && slot != CHARGING_SLOT)) {
            event.setCancelled(true);
        } else if (slot >= top.getSize() && event.isShiftClick()) {
            event.setCancelled(true);
            ItemStack source = event.getCurrentItem();
            ItemStack charging = top.getItem(CHARGING_SLOT);
            if (source == null || source.isEmpty() || (charging != null && !charging.isSimilar(source))) return;

            int existing = charging == null ? 0 : charging.getAmount();
            int moved = Math.min(source.getAmount(), Math.min(source.getMaxStackSize(), top.getMaxStackSize()) - existing);
            if (moved <= 0) return;
            top.setItem(CHARGING_SLOT, source.asQuantity(existing + moved));
            event.setCurrentItem(moved == source.getAmount() ? null : source.asQuantity(source.getAmount() - moved));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (top.getHolder(false) instanceof Session
                && event.getRawSlots().stream().anyMatch(slot -> slot < top.getSize() && slot != CHARGING_SLOT)) {
            event.setCancelled(true);
        }
    }

    private static final class Session implements InventoryHolder {
        private final BlockInteractData interaction;
        private final Location center;
        private final Inventory inventory;
        private int displayedEnergy;
        private int displayedFill;

        private Session(BlockInteractData interaction) {
            this.interaction = interaction;
            this.center = interaction.location().toCenterLocation();
            int maxEnergy = getBlock().getMaxStoredEnergy();
            int energy = storedEnergy(maxEnergy);
            this.displayedFill = MenuTextures.Gauge.ENERGY_CUBE.fill(energy, maxEnergy);
            this.inventory = Bukkit.createInventory(this, 18, MenuTextures.Gauge.ENERGY_CUBE.title(displayedFill));
            updateTooltip(energy);
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
        }

        public @NotNull EnergyCubeBlock getBlock() {
            return (EnergyCubeBlock) interaction.data().getBlock();
        }

        private boolean isOpen() {
            Player player = interaction.player();
            return player.isOnline() && player.getOpenInventory().getTopInventory().getHolder(false) == this;
        }

        private boolean isInRange() {
            Location playerLocation = interaction.player().getLocation();
            if (playerLocation.getWorld() != center.getWorld()
                    || playerLocation.distanceSquared(center) > MAX_DISTANCE_SQUARED
                    || !center.getWorld().isChunkLoaded(center.getBlockX() >> 4, center.getBlockZ() >> 4)) {
                return false;
            }
            RegionFile region = interaction.electronics().getRegionIfLoaded(center);
            return region != null && region.getBlockData(center) == interaction.data();
        }

        private int storedEnergy(int maxEnergy) {
            return Math.clamp(interaction.data().getDataOrDefault(EnergyCubeBlock.STORED_ENERGY, 0),
                    0, maxEnergy);
        }

        private void updateTooltip(int energy) {
            Component label = Component.text(String.format(Locale.ROOT, "蓄電量 %,d / %,d %s",
                    energy, getBlock().getMaxStoredEnergy(), Identifiers.ENERGY_UNIT));
            inventory.setItem(GAUGE_TOOLTIP_SLOT, MenuTextures.transparentTooltip(label));
            displayedEnergy = energy;
        }

        private void render() {
            int maxEnergy = getBlock().getMaxStoredEnergy();
            int energy = storedEnergy(maxEnergy);
            if (energy == displayedEnergy) return;

            updateTooltip(energy);
            int fill = MenuTextures.Gauge.ENERGY_CUBE.fill(energy, maxEnergy);
            if (fill != displayedFill) {
                MenuTextures.updateTitle(interaction.player(), MenuTextures.Gauge.ENERGY_CUBE.title(fill));
                displayedFill = fill;
            }
        }

        private void returnChargingItem() {
            ItemStack item = inventory.getItem(CHARGING_SLOT);
            if (item == null || item.isEmpty()) return;

            Player player = interaction.player();
            inventory.clear(CHARGING_SLOT);
            for (ItemStack remaining : player.getInventory().addItem(item).values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), remaining);
            }
        }
    }
}
