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

public record SimpleBlockDisplay(ItemStack item) implements BlockDisplay {
    @Override
    public @Nullable BlockDataBaseProperties destroy(@NotNull Location location) {
        if (location.getBlock().getType() != Material.GLASS) return null;
        location.getBlock().setType(Material.AIR, false);
        World world = Objects.requireNonNull(location.getWorld(), "provided location has no world");byte[] data = null;
        for (ItemDisplay itemDisplay : world.getNearbyEntitiesByType(ItemDisplay.class, entityLocation(location), 0.1, entity -> entity.getPersistentDataContainer().has(Identifiers.BLOCK_TYPE, PersistentDataType.BYTE_ARRAY))) {
            data = itemDisplay.getPersistentDataContainer().get(Identifiers.BLOCK_TYPE, PersistentDataType.BYTE_ARRAY);
            itemDisplay.remove();
        }
        if (data == null) return null;
        return BlockDataBaseProperties.deserializeFromBytes(data);
    }

    @Override
    public void spawnBlock(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> data) {
        location.getBlock().setType(Material.GLASS, false);
        World world = Objects.requireNonNull(location.getWorld(), "provided location has no world");
        world.spawn(entityLocation(location), ItemDisplay.class, entity -> {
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

    public @NotNull Location entityLocation(@NotNull Location location) {
        return new Location(location.getWorld(), location.getBlockX() + 0.5, location.getBlockY() + 0.5, location.getBlockZ() + 0.5);
    }
}
