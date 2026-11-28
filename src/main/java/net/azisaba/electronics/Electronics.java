package net.azisaba.electronics;

import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.RegionFile;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Electronics {
    void openGeneratorMenu(@NotNull BlockInteractData interaction);

    void openMicrowaveMenu(@NotNull BlockInteractData interaction);

    void openPoweredProcessingMenu(@NotNull BlockInteractData interaction);

    void openRecipeMenu(@NotNull Player player, boolean electronicsOnly);

    void openEnergyCubeMenu(@NotNull BlockInteractData interaction);

    @NotNull
    RegionFile getRegion(@NotNull Location location);

    @Nullable
    RegionFile getRegionIfLoaded(@NotNull Location location);

    void unloadRegion(@NotNull World world, int regionX, int regionZ);
}
