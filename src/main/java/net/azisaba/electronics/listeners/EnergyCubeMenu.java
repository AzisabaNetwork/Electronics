package net.azisaba.electronics.listeners;

import net.azisaba.electronics.Identifiers;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.BasicEnergyCubeBlock;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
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
    private static final int BAR_SIZE = 9;
    private static final int STATUS_SLOT = 4;
    private static final double MAX_DISTANCE_SQUARED = 64;
    private final Set<Session> sessions = new HashSet<>();

    public void open(BlockInteractData interaction) {
        Session session = new Session(interaction);
        session.render();
        interaction.player().openInventory(session.inventory);
        if (session.isOpen()) {
            sessions.add(session);
        }
    }

    public void refresh() {
        for (Session session : List.copyOf(sessions)) {
            if (!session.isOpen()) {
                sessions.remove(session);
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
        }
        sessions.clear();
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getView().getTopInventory().getHolder(false) instanceof Session session) {
            sessions.remove(session);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        Inventory top = event.getView().getTopInventory();
        int slot = event.getRawSlot();
        if (top.getHolder(false) instanceof Session
                && ((slot >= 0 && slot < top.getSize()) || event.isShiftClick() || event.getClick() == ClickType.DOUBLE_CLICK)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        Inventory top = event.getView().getTopInventory();
        if (top.getHolder(false) instanceof Session
                && event.getRawSlots().stream().anyMatch(slot -> slot < top.getSize())) {
            event.setCancelled(true);
        }
    }

    private static final class Session implements InventoryHolder {
        private final BlockInteractData interaction;
        private final Location center;
        private final Inventory inventory;
        private int displayedEnergy = -1;

        private Session(BlockInteractData interaction) {
            this.interaction = interaction;
            this.center = interaction.location().toCenterLocation();
            this.inventory = Bukkit.createInventory(this, BAR_SIZE * 2, interaction.data().getBlock().getDisplayName());
        }

        @Override
        public @NotNull Inventory getInventory() {
            return inventory;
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

        private void render() {
            int capacity = BasicEnergyCubeBlock.MAX_STORED_ENERGY;
            int energy = Math.clamp(interaction.data().getDataOrDefault(BasicEnergyCubeBlock.STORED_ENERGY, 0), 0, capacity);
            if (energy == displayedEnergy) return;

            Component amount = Component.text(String.format(Locale.ROOT, "%,d / %,d %s", energy, capacity, Identifiers.ENERGY_UNIT));
            Component charge = Component.text("蓄電量 ").append(amount).decoration(TextDecoration.ITALIC, false);
            inventory.setItem(STATUS_SLOT, icon(Material.REDSTONE, charge));

            for (int segment = 0; segment < BAR_SIZE; segment++) {
                int fill = energy * BAR_SIZE - segment * capacity;
                Material color = Material.GRAY_STAINED_GLASS_PANE;
                if (fill >= capacity) {
                    color = Material.LIME_STAINED_GLASS_PANE;
                } else if (fill > 0) {
                    color = Material.YELLOW_STAINED_GLASS_PANE;
                }
                inventory.setItem(BAR_SIZE + segment, icon(color, charge));
            }
            displayedEnergy = energy;
        }

        private static ItemStack icon(Material material, Component label) {
            ItemStack item = ItemStack.of(material);
            item.editMeta(meta -> meta.displayName(label));
            return item;
        }
    }
}
