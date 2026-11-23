package net.azisaba.electronics;

import net.azisaba.electronics.command.CommandManager;
import net.azisaba.electronics.listeners.BlockListener;
import net.azisaba.electronics.listeners.ChunkListener;
import net.azisaba.electronics.listeners.PlayerListener;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ElectronicsPlugin extends JavaPlugin implements Electronics {
    private final List<RegionFile> loadedRegions = new ArrayList<>();
    private final ReentrantReadWriteLock loadedRegionsLock = new ReentrantReadWriteLock();

    @Override
    public void onEnable() {
        Registries.bootstrap();
        Objects.requireNonNull(getCommand("electronics")).setExecutor(new CommandManager(this));
        registerListeners();
        registerScheduler();
    }

    @Override
    public void onDisable() {
        loadedRegionsLock.writeLock().lock();
        try {
            loadedRegions.forEach(regionFile -> {
                try {
                    regionFile.save();
                } catch (IOException e) {
                    getSLF4JLogger().error("Failed to save region {}; pending data will be lost", regionFile, e);
                }
            });
        } finally {
            loadedRegionsLock.writeLock().unlock();
        }
        getSLF4JLogger().info("Saved {} regions", loadedRegions.size());
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new ChunkListener(this), this);
        getServer().getPluginManager().registerEvents(new BlockListener(this), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
    }

    private void registerScheduler() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            loadedRegionsLock.readLock().lock();
            try {
                loadedRegions.forEach(regionFile -> {
                    for (BaseElectronicsBlockData<?> blockData : regionFile.getStatesCopy().values()) {
                        blockData.getBlock().tick(this, blockData);
                    }
                });
            } finally {
                loadedRegionsLock.readLock().unlock();
            }
        }, 1, 1);
    }

    @Override
    public @NotNull RegionFile getRegion(@NotNull Location location) {
        loadedRegionsLock.writeLock().lock();
        try {
            RegionFile loaded = getRegionIfLoaded(location);
            if (loaded != null) {
                return loaded;
            }

            String worldName = location.getWorld().getName();
            int regionX = RegionFile.getRegionPos(location.getBlockX());
            int regionZ = RegionFile.getRegionPos(location.getBlockZ());
            Path path = RegionFile.getRegionFilePath(worldName, regionX, regionZ);
            RegionFile regionFile = Files.exists(path)
                    ? RegionFile.load(path)
                    : RegionFile.create(worldName, regionX, regionZ);
            loadedRegions.add(regionFile);
            return regionFile;
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            loadedRegionsLock.writeLock().unlock();
        }
    }

    @Override
    public @Nullable RegionFile getRegionIfLoaded(@NotNull Location location) {
        loadedRegionsLock.readLock().lock();
        try {
            return loadedRegions.stream().filter(regionFile -> regionFile.contains(location)).findFirst().orElse(null);
        } finally {
            loadedRegionsLock.readLock().unlock();
        }
    }

    @Override
    public void unloadRegion(@NotNull World world, int regionX, int regionZ) {
        RegionFile regionFile;
        loadedRegionsLock.readLock().lock();
        try {
            regionFile =
                    loadedRegions.stream()
                            .filter(r -> r.getWorld().equals(world.getName()) && r.getRegionX() == regionX && r.getRegionZ() == regionZ)
                            .findFirst()
                            .orElse(null);
        } finally {
            loadedRegionsLock.readLock().unlock();
        }
        if (regionFile == null) return;
        try {
            regionFile.save();
        } catch (Exception e) {
            getSLF4JLogger().error("Failed to save region {}; pending data will be lost", regionFile, e);
        }
        loadedRegionsLock.writeLock().lock();
        try {
            loadedRegions.remove(regionFile);
        } finally {
            loadedRegionsLock.writeLock().unlock();
        }
    }
}
