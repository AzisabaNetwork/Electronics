package net.azisaba.electronics.world.block.display;

import net.azisaba.electronics.Identifiers;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.BlockDataBaseProperties;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.Objects;

public class SimpleBlockDisplay implements BlockDisplay {
    private final ItemStack item;

    public SimpleBlockDisplay(ItemStack item) {
        this.item = item;
    }

    @Override
    public @Nullable BlockDataBaseProperties destroy(@NotNull Location location) {
        if (location.getBlock().getType() != Material.GLASS) return null;
        location.getBlock().setType(Material.AIR, true);
        World world = Objects.requireNonNull(location.getWorld(), "provided location has no world");
        BlockDataBaseProperties baseProperties = null;
        for (ItemDisplay itemDisplay : world.getNearbyEntitiesByType(ItemDisplay.class, entityLocation(location), 1.1, entity -> entity.getPersistentDataContainer().has(Identifiers.BLOCK_TYPE, PersistentDataType.BYTE_ARRAY))) {
            byte[] localData = itemDisplay.getPersistentDataContainer().get(Identifiers.BLOCK_TYPE, PersistentDataType.BYTE_ARRAY);
            if (localData == null) continue;
            BlockDataBaseProperties localBaseProperties = BlockDataBaseProperties.deserializeFromBytes(localData);
            if (localBaseProperties.x() != location.getBlock().getX() || localBaseProperties.y() != location.getBlock().getY() || localBaseProperties.z() != location.getBlock().getZ())
                continue;
            baseProperties = localBaseProperties;
            itemDisplay.remove();
        }
        return baseProperties;
    }

    @Override
    public void spawnBlock(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> data) {
        location.getBlock().setType(Material.GLASS, true);
        World world = Objects.requireNonNull(location.getWorld(), "provided location has no world");
        Location displayLocation = entityLocation(location);
        displayLocation.setYaw(entityYaw(data));
        world.spawn(displayLocation, ItemDisplay.class, entity -> {
            entity.getPersistentDataContainer().set(Identifiers.BLOCK_TYPE, PersistentDataType.BYTE_ARRAY, data.getBaseProperties().serializeAsBytes());
            entity.setItemStack(item);
            entity.setTransformation(
                    new Transformation(
                            new Vector3f(0, 0, 0),
                            new AxisAngle4f(0, 0, 0, 0),
                            new Vector3f(1.0001F, 1.0001F, 1.0001F),
                            new AxisAngle4f(0, 0, 0, 0)
                    )
            );
            entity.setInvulnerable(true);
        });
    }

    protected float entityYaw(@NotNull BaseElectronicsBlockData<?> data) {
        return 0;
    }

    public @NotNull Location entityLocation(@NotNull Location location) {
        return new Location(location.getWorld(), location.getBlockX() + 0.5, location.getBlockY() + 0.5, location.getBlockZ() + 0.5);
    }

    public ItemStack item() {
        return item;
    }
}
