package net.azisaba.electronics.world.block.display;

import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.BlockDataBaseProperties;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface BlockDisplay {
    static @NotNull BlockDisplay simple(@NotNull ItemStack item) {
        return new SimpleBlockDisplay(item);
    }

    @Nullable BlockDataBaseProperties destroy(@NotNull Location location);

    void spawnBlock(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> data);
}
