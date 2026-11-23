package net.azisaba.electronics;

import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public enum AxisX {
    SOUTH(270),
    WEST(0),
    NORTH(90),
    EAST(180);

    public final int yaw;

    AxisX(int yaw) {
        this.yaw = yaw;
    }

    @Contract(pure = true)
    public @NotNull BlockFace getBlockFace() {
        return switch (this) {
            case SOUTH -> BlockFace.SOUTH;
            case WEST -> BlockFace.WEST;
            case NORTH -> BlockFace.NORTH;
            case EAST -> BlockFace.EAST;
        };
    }
}
