package net.azisaba.electronics.world.block;

import net.azisaba.electronics.Electronics;
import net.azisaba.electronics.util.Named;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.BlockDataBaseProperties;
import net.azisaba.electronics.world.block.state.ElectronicsBlockData;
import net.azisaba.electronics.world.item.ElectronicsItem;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public abstract class ElectronicsBlock implements Named {
    private final String name;
    private final BlockProperties properties;

    public ElectronicsBlock(@NotNull String name, @NotNull BlockProperties properties) {
        this.name = Objects.requireNonNull(name, "name");
        this.properties = Objects.requireNonNull(properties, "properties");
    }

    @Override
    public final @NotNull String getName() {
        return name;
    }

    public final @NotNull BlockProperties getProperties() {
        return properties;
    }

    public final void interact(@NotNull Electronics electronics, @NotNull PlayerInteractEvent e, @NotNull BaseElectronicsBlockData<?> blockData) {
        Location blockLocation = Objects.requireNonNull(e.getClickedBlock()).getLocation();
        if (!checkBlockData(blockData, blockLocation)) {
            throw new IllegalArgumentException("Block data is not valid for this block; expected " + getName() + "@" + blockLocation + " but got " + blockData);
        }
        Player player = e.getPlayer();
        BlockFace clickedFace = e.getBlockFace();
        EquipmentSlot hand = e.getHand();
        ItemStack item = e.getItem();
        BlockInteractData interactData = new BlockInteractData(electronics, blockData, blockLocation, player, clickedFace, hand, false);
        InteractResult result;
        if (item != null) {
            result = interactWithItem(interactData, item);
        } else {
            result = interactWithoutItem(interactData);
        }
        if (result == InteractResult.SUCCESS) {
            e.setCancelled(true);
        }
        if (result == InteractResult.SUCCESS || properties.swingHandOnInteract()) {
            e.getPlayer().swingMainHand();
        }
    }

    public final void destroy(@NotNull Electronics electronics, @Nullable Player player, @NotNull Location location, @NotNull BaseElectronicsBlockData<?> blockData, @NotNull Runnable doCancel) {
        AtomicBoolean cancel = new AtomicBoolean(false);
        onDestroy(electronics, blockData, location, player, cancel);
        if (cancel.get()) {
            doCancel.run();
            return;
        }
        getBlockDisplay().destroy(location);
        electronics.getRegion(location).removeBlockData(location);
    }

    /**
     * Checks if the block data is valid for this block.
     * @param blockData the block data
     * @param blockLocation the location of the block
     * @return true if the block data is valid for this block
     */
    protected boolean checkBlockData(@NotNull BaseElectronicsBlockData<?> blockData, @NotNull Location blockLocation) {
        BlockDataBaseProperties baseProperties = blockData.getBaseProperties();
        return baseProperties.ownerBlockId().equals(getName()) &&
                baseProperties.x() == blockLocation.getBlockX() &&
                baseProperties.y() == blockLocation.getBlockY() &&
                baseProperties.z() == blockLocation.getBlockZ();
    }

    public void tick(@NotNull RegionFile region, @NotNull World world, @NotNull BaseElectronicsBlockData<?> blockData) {
    }

    /**
     * Called when the block is removed. This method is called after the block is destroyed and removed from the region.
     * @param location the original location of the block
     * @param blockData the original block data
     */
    public void onRemove(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> blockData) {
    }

    public @NotNull InteractResult onWrench(@NotNull BlockInteractData data) {
        return InteractResult.PASS;
    }

    /**
     * Called when the block is about to be destroyed. This event is cancellable via {@link BlockInteractData#setCancelled(boolean)}
     * @param electronics the electronics
     * @param blockData block data
     * @param location the original location of the block
     * @param player the player who is destroying the block (null if the block is destroyed by other means)
     * @param cancel the cancellation flag
     */
    protected void onDestroy(
            @NotNull Electronics electronics,
            @NotNull BaseElectronicsBlockData<?> blockData,
            @NotNull Location location,
            @Nullable Player player,
            @NotNull AtomicBoolean cancel) {
    }

    protected @NotNull InteractResult interactWithoutItem(@NotNull BlockInteractData data) {
        return InteractResult.PASS;
    }

    protected @NotNull InteractResult interactWithItem(@NotNull BlockInteractData data, @NotNull ItemStack item) {
        if (data.player().isSneaking()) {
            return InteractResult.PASS;
        }
        return interactWithoutItem(data);
    }

    protected final BlockDataBaseProperties createBaseProperties(@NotNull Location location) {
        return new BlockDataBaseProperties(getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public @NotNull BaseElectronicsBlockData<?> createBlockData(@NotNull Location location, @NotNull ElectronicsItem item, @NotNull ItemStack itemStack) {
        return new ElectronicsBlockData(createBaseProperties(location));
    }

    public @NotNull BaseElectronicsBlockData<?> createBlockData(@NotNull Location location, @NotNull ElectronicsItem item,
                                                               @NotNull ItemStack itemStack, @NotNull BlockFace placerFacing) {
        return createBlockData(location, item, itemStack);
    }

    public abstract @NotNull BlockDisplay getBlockDisplay();

    public void writeRecoveryData(@NotNull ItemStack itemStack, @NotNull BaseElectronicsBlockData<?> blockData) {
    }

    public abstract @NotNull ItemStack defaultItemStack();

    public @NotNull Component getDisplayName() {
        return Component.text(getCapitalizedName());
    }
}
