package net.azisaba.electronics.world.block;

import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import org.bukkit.World;

import java.util.function.IntUnaryOperator;

public interface EnergyConsumer extends EnergyReceiver {
    // Accept a power offer and return the amount used during this tick.
    IntUnaryOperator createEnergyInput(World world, BaseElectronicsBlockData<?> data);

    default IntUnaryOperator createEnergyInput(World world, RegionFile region, BaseElectronicsBlockData<?> data) {
        return createEnergyInput(world, data);
    }
}
