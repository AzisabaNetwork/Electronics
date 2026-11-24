package net.azisaba.electronics.listeners;

import net.azisaba.electronics.ElectronicsPlugin;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.ElectronicsBlock;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.item.BlockItem;
import net.azisaba.electronics.world.item.ElectronicsItem;
import net.azisaba.electronics.world.item.ElectronicsItems;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

public class BlockListener implements Listener {
    private final ElectronicsPlugin plugin;

    public BlockListener(ElectronicsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        Location location = e.getBlock().getLocation();
        RegionFile region = plugin.getRegion(location);
        BaseElectronicsBlockData<?> blockData = region.getBlockData(location);
        if (blockData == null) return;
        blockData.getBlock().destroy(plugin, e, blockData);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent e) {
        if (!e.canBuild()) return;
        ItemStack itemStack = e.getItemInHand();
        ElectronicsItem item = ElectronicsItems.resolveItem(itemStack);
        if (!(item instanceof BlockItem blockItem)) return;
        Location location = e.getBlock().getLocation();
        RegionFile region = plugin.getRegion(location);
        BaseElectronicsBlockData<?> blockData = blockItem.getBlock().createBlockData(location, item, itemStack);
        region.setBlockData(location, blockData);
        ElectronicsBlock block = blockData.getBlock();
        block.getBlockDisplay().spawnBlock(location, blockData);
    }
}
