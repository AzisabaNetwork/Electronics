package net.azisaba.electronics.world.block.display;

import net.azisaba.electronics.Identifiers;
import net.azisaba.electronics.world.block.BasicEnergyCubeBlock;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.BlockDataBaseProperties;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class EnergyCubeBlockDisplay extends SimpleBlockDisplay {
    public static final NamespacedKey OUTPUT_FACE = new NamespacedKey("electronics", "output_face");

    public EnergyCubeBlockDisplay(@NotNull ItemStack item) {
        super(item);
    }

    @Override
    public void spawnBlock(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> data) {
        super.spawnBlock(location, data);
        updateOutputFace(location, data);
    }

    public void updateOutputFace(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> data) {
        destroyOutputFace(location);
        BlockFace face = data.getData(BasicEnergyCubeBlock.OUTPUT_FACE);
        if (face == null || !face.isCartesian()) return;

        Location center = entityLocation(location);
        Vector3f offset = new Vector3f(face.getModX(), face.getModY(), face.getModZ()).mul(0.52F);
        Vector3f size = new Vector3f(
                face.getModX() == 0 ? 0.35F : 0.035F,
                face.getModY() == 0 ? 0.35F : 0.035F,
                face.getModZ() == 0 ? 0.35F : 0.035F
        );

        // Keep the entity in the cube's own chunk even when the marker faces a chunk border.
        center.getWorld().spawn(center, ItemDisplay.class, marker -> {
            var tags = marker.getPersistentDataContainer();
            tags.set(Identifiers.BLOCK_TYPE, PersistentDataType.BYTE_ARRAY, data.getBaseProperties().serializeAsBytes());
            tags.set(OUTPUT_FACE, PersistentDataType.BOOLEAN, true);
            marker.setItemStack(ItemStack.of(Material.REDSTONE_BLOCK));
            marker.setTransformation(new Transformation(offset, new Quaternionf(), size, new Quaternionf()));
            marker.setInvulnerable(true);
        });
    }

    public void destroyOutputFace(@NotNull Location location) {
        for (ItemDisplay itemDisplay : entityLocation(location).getNearbyEntitiesByType(ItemDisplay.class, 0.1)) {
            boolean isOutputFace = itemDisplay.getPersistentDataContainer().getOrDefault(OUTPUT_FACE, PersistentDataType.BOOLEAN, false);
            if (!isOutputFace) continue;
            byte[] localData = itemDisplay.getPersistentDataContainer().get(Identifiers.BLOCK_TYPE, PersistentDataType.BYTE_ARRAY);
            if (localData == null) continue;
            BlockDataBaseProperties localBaseProperties = BlockDataBaseProperties.deserializeFromBytes(localData);
            if (localBaseProperties.x() != location.getBlockX()
                    || localBaseProperties.y() != location.getBlockY()
                    || localBaseProperties.z() != location.getBlockZ()) {
                continue;
            }
            itemDisplay.remove();
        }
    }
}
