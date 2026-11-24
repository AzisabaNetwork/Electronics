package net.azisaba.electronics.listeners;

import net.azisaba.electronics.ElectronicsPlugin;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.item.ElectronicsItem;
import net.azisaba.electronics.world.item.ElectronicsItems;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class PlayerListener implements Listener {
    private final ElectronicsPlugin plugin;

    public PlayerListener(ElectronicsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent e) {
        if (e.getHand() != EquipmentSlot.HAND) return;
        ItemStack itemStack = e.getItem();
        ElectronicsItem item = null;
        if (itemStack != null) {
            item = ElectronicsItems.resolveItem(itemStack);
        }
        Block clickedBlock = e.getClickedBlock();
        if (clickedBlock == null) {
            if (item != null) {
                if (item.use(e.getPlayer(), itemStack) == InteractResult.SUCCESS) {
                    e.getPlayer().swingMainHand();
                }
            }
            return;
        }
        Location location = clickedBlock.getLocation();
        RegionFile region = plugin.getRegion(location);
        BaseElectronicsBlockData<?> blockData = region.getBlockData(location);
        if (blockData == null) return;
        BlockInteractData data = new BlockInteractData(plugin, blockData, location, e.getPlayer(), e.getBlockFace(), e.getHand(), true);
        if (item != null && e.getAction().isRightClick()) {
            if (item.useOn(data, itemStack) == InteractResult.SUCCESS) {
                e.getPlayer().swingMainHand();
            }
            if (data.isCancelled()) {
                e.setCancelled(true);
                return;
            }
        }
        if (e.getAction().isRightClick()) {
            blockData.getBlock().interact(plugin, e, blockData);
        }
    }
}
