package net.azisaba.electronics.world.block;

import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.World;

import java.util.Map;
import java.util.WeakHashMap;

final class MachineRunningSound {
    private static final int INTERVAL_TICKS = 6;
    private static final Map<BaseElectronicsBlockData<?>, Long> LAST_PLAYED = new WeakHashMap<>();

    private MachineRunningSound() {
    }

    static void play(World world, BaseElectronicsBlockData<?> data) {
        long now = world.getGameTime();
        Long last = LAST_PLAYED.get(data);
        if (last != null && now - last < INTERVAL_TICKS) return;

        var position = data.getBaseProperties();
        Location center = new Location(world, position.x() + 0.5, position.y() + 0.5, position.z() + 0.5);
        world.playSound(center, "electronics:microwave.running", SoundCategory.BLOCKS, 0.55f, 1);
        LAST_PLAYED.put(data, now);
    }

    static void reset(BaseElectronicsBlockData<?> data) {
        LAST_PLAYED.remove(data);
    }
}
