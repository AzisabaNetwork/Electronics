package net.azisaba.electronics.world.block;

import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import org.bukkit.block.BlockFace;

public interface EnergyStorage {
    IntegerKey energyKey();

    int energyCapacity();

    int energyOutputLimit();

    default int energyInputLimit() {
        return 0;
    }

    boolean canOutput(BaseElectronicsBlockData<?> data, BlockFace face);

    default boolean canInput(BaseElectronicsBlockData<?> data, BlockFace face) {
        return energyInputLimit() > 0 && !canOutput(data, face);
    }
}
