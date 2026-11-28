package net.azisaba.electronics.world.block;

import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.item.ElectronicsItems;
import org.bukkit.Location;

public final class MachineUpgrades {
    public static final int MAX_OVERCLOCKERS = 8;
    public static final IntegerKey OVERCLOCKERS = new IntegerKey("overclockers");
    public static final IntegerKey AUTO_PROCESSING = new IntegerKey("auto_processing");
    public static final IntegerKey CYCLE_OVERCLOCKERS = new IntegerKey("cycle_overclockers");

    private MachineUpgrades() {
    }

    public static int overclockers(BaseElectronicsBlockData<?> data) {
        return Math.clamp(data.getDataOrDefault(OVERCLOCKERS, 0), 0, MAX_OVERCLOCKERS);
    }

    public static int cycleOverclockers(BaseElectronicsBlockData<?> data) {
        return Math.clamp(data.getDataOrDefault(CYCLE_OVERCLOCKERS, 0), 0, MAX_OVERCLOCKERS);
    }

    public static boolean autoProcessing(BaseElectronicsBlockData<?> data) {
        return data.getDataOrDefault(AUTO_PROCESSING, 0) > 0;
    }

    public static int inputLimit(int base, int overclockers) {
        return base * (4 + overclockers) / 4;
    }

    public static void drop(Location location, BaseElectronicsBlockData<?> data) {
        int count = overclockers(data);
        boolean automatic = autoProcessing(data);
        data.removeData(OVERCLOCKERS);
        data.removeData(AUTO_PROCESSING);
        if (count > 0) {
            location.getWorld().dropItemNaturally(location.toCenterLocation(),
                    ElectronicsItems.OVERCLOCKER_UPGRADE.defaultItemStack().asQuantity(count));
        }
        if (automatic) {
            location.getWorld().dropItemNaturally(location.toCenterLocation(),
                    ElectronicsItems.AUTO_PROCESSING_UPGRADE.defaultItemStack());
        }
    }
}
