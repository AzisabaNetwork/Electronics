package net.azisaba.electronics.world;

import net.azisaba.electronics.Electronics;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class BlockInteractData {
    private final @NotNull Electronics electronics;
    private final @NotNull BaseElectronicsBlockData<?> data;
    private final @NotNull Location location;
    private final @NotNull Player player;
    private final @Nullable BlockFace clickedFace;
    private final @Nullable EquipmentSlot hand;
    private final boolean cancellable;
    private boolean cancelled = false;

    public BlockInteractData(
            @NotNull Electronics electronics,
            @NotNull BaseElectronicsBlockData<?> data,
            @NotNull Location location,
            @NotNull Player player,
            @Nullable BlockFace clickedFace,
            @Nullable EquipmentSlot hand,
            boolean cancellable
    ) {
        this.electronics = electronics;
        this.data = data;
        this.location = location;
        this.player = player;
        this.clickedFace = clickedFace;
        this.hand = hand;
        this.cancellable = cancellable;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        if (!cancellable) {
            throw new IllegalStateException("Event is not cancellable");
        }
        this.cancelled = cancelled;
    }

    public boolean isCancellable() {
        return cancellable;
    }

    public @NotNull Electronics electronics() {
        return electronics;
    }

    public @NotNull BaseElectronicsBlockData<?> data() {
        return data;
    }

    public @NotNull Location location() {
        return location;
    }

    public @NotNull Player player() {
        return player;
    }

    public @Nullable BlockFace clickedFace() {
        return clickedFace;
    }

    public @Nullable EquipmentSlot hand() {
        return hand;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (BlockInteractData) obj;
        return Objects.equals(this.data, that.data) &&
                Objects.equals(this.location, that.location) &&
                Objects.equals(this.player, that.player) &&
                Objects.equals(this.clickedFace, that.clickedFace) &&
                Objects.equals(this.hand, that.hand);
    }

    @Override
    public int hashCode() {
        return Objects.hash(data, location, player, clickedFace, hand);
    }

    @Override
    public String toString() {
        return "BlockInteractData[" +
                "data=" + data + ", " +
                "location=" + location + ", " +
                "player=" + player + ", " +
                "clickedFace=" + clickedFace + ", " +
                "hand=" + hand + ']';
    }

}
