package net.azisaba.electronics.listeners;

import net.azisaba.electronics.ElectronicsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

public class ChunkListener implements Listener {
    private final ElectronicsPlugin plugin;

    public ChunkListener(ElectronicsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent e) {
        plugin.loadRegionForChunk(e.getChunk());
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent e) {
        int chunkX = e.getChunk().getX();
        int chunkZ = e.getChunk().getZ();
        World world = e.getWorld();
        Bukkit.getScheduler().runTask(plugin, () -> plugin.unloadRegion(world, chunkX >> 5, chunkZ >> 5));
    }
}
