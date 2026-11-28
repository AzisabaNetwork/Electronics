package net.azisaba.electronics;

import net.azisaba.electronics.command.CommandManager;
import net.azisaba.electronics.listeners.BlockListener;
import net.azisaba.electronics.listeners.ChunkListener;
import net.azisaba.electronics.listeners.EnergyCubeMenu;
import net.azisaba.electronics.listeners.GeneratorMenu;
import net.azisaba.electronics.listeners.ProcessingMenu;
import net.azisaba.electronics.listeners.RecipeMenu;
import net.azisaba.electronics.listeners.PlayerListener;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.EnergyTransfer;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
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
    private final GeneratorMenu generatorMenu = new GeneratorMenu(this);
    private final EnergyCubeMenu energyCubeMenu = new EnergyCubeMenu();
    private final ProcessingMenu processingMenu = new ProcessingMenu(this);
    private final RecipeMenu recipeMenu = new RecipeMenu(this);
    private final ElectronicsRecipes recipes = new ElectronicsRecipes(this);

    @Override
    public void openMicrowaveMenu(@NotNull BlockInteractData interaction) {
        processingMenu.open(interaction);
    }

    @Override
    public void openPoweredProcessingMenu(@NotNull BlockInteractData interaction) {
        processingMenu.open(interaction);
    }

    @Override
    public void openRecipeMenu(@NotNull Player player, boolean electronicsOnly) {
        recipeMenu.open(player, electronicsOnly);
    }

    @Override
    public void openGeneratorMenu(@NotNull BlockInteractData interaction) {
        generatorMenu.open(interaction);
    }

    @Override
    public void openEnergyCubeMenu(@NotNull BlockInteractData interaction) {
        energyCubeMenu.open(interaction);
    }

    @Override
    public void onEnable() {
        Registries.bootstrap();
        recipes.register();
        Objects.requireNonNull(getCommand("electronics")).setExecutor(new CommandManager(this));
        registerListeners();
        registerScheduler();
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                loadRegionForChunk(chunk);
            }
        }
    }

    @Override
    public void onDisable() {
        recipes.unregister();
        generatorMenu.closeAll();
        energyCubeMenu.closeAll();
        processingMenu.closeAll();
        recipeMenu.closeAll();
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
        getServer().getPluginManager().registerEvents(generatorMenu, this);
        getServer().getPluginManager().registerEvents(energyCubeMenu, this);
        getServer().getPluginManager().registerEvents(processingMenu, this);
        getServer().getPluginManager().registerEvents(recipeMenu, this);
    }

    private void registerScheduler() {
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            EnergyTransfer energyTransfer = new EnergyTransfer();
            List<RegionFile> regions;
            loadedRegionsLock.readLock().lock();
            try {
                regions = List.copyOf(loadedRegions);
            } finally {
                loadedRegionsLock.readLock().unlock();
            }
            // Machine ticks can dispatch Bukkit events whose listeners load another region.
            regions.forEach(regionFile -> {
                World world = Bukkit.getWorld(regionFile.getWorld());
                if (world == null) return;
                for (BaseElectronicsBlockData<?> blockData : regionFile.getStatesCopy().values()) {
                    var position = blockData.getBaseProperties();
                    if (!world.isChunkLoaded(position.x() >> 4, position.z() >> 4)) continue;
                    Location location = new Location(world, position.x(), position.y(), position.z());
                    if (regionFile.getBlockData(location) != blockData) continue;
                    blockData.getBlock().tick(regionFile, world, blockData);
                    if (world.isChunkLoaded(position.x() >> 4, position.z() >> 4)
                            && regionFile.getBlockData(location) == blockData) {
                        energyTransfer.add(world, regionFile, blockData);
                    }
                }
            });
            energyTransfer.transfer();
            generatorMenu.refresh();
            energyCubeMenu.refresh();
            processingMenu.refresh();
        }, 1, 1);
    }

    public void loadRegionForChunk(@NotNull Chunk chunk) {
        World world = chunk.getWorld();
        Location location = new Location(world, chunk.getX() << 4, 0, chunk.getZ() << 4);
        if (getRegionIfLoaded(location) == null && Files.exists(RegionFile.getRegionFilePath(
                world.getName(), RegionFile.getRegionPos(location.getBlockX()), RegionFile.getRegionPos(location.getBlockZ())))) {
            getRegion(location);
        }
    }

    @Override
    public @NotNull RegionFile getRegion(@NotNull Location location) {
        RegionFile loaded = getRegionIfLoaded(location);
        if (loaded != null) {
            return loaded;
        }

        loadedRegionsLock.writeLock().lock();
        try {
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
        for (BaseElectronicsBlockData<?> blockData : regionFile.getStatesCopy().values()) {
            var position = blockData.getBaseProperties();
            if (world.isChunkLoaded(position.x() >> 4, position.z() >> 4)) return;
        }
        try {
            regionFile.save();
        } catch (Exception e) {
            getSLF4JLogger().error("Failed to save region {}; keeping it loaded for retry", regionFile, e);
            return;
        }
        loadedRegionsLock.writeLock().lock();
        try {
            loadedRegions.remove(regionFile);
        } finally {
            loadedRegionsLock.writeLock().unlock();
        }
    }
}
