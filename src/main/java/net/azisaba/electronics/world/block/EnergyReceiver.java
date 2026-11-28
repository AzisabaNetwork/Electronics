package net.azisaba.electronics.world.block;

import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import org.bukkit.block.BlockFace;

public interface EnergyReceiver {
    int energyInputLimit();

    default int energyInputLimit(BaseElectronicsBlockData<?> data) {
        return energyInputLimit();
    }

    boolean canInput(BaseElectronicsBlockData<?> data, BlockFace face);
}
