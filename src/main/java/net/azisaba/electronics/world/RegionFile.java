package net.azisaba.electronics.world;

import net.azisaba.electronics.serialization.codec.CodecMap;
import net.azisaba.electronics.serialization.codec.ExtraCodecs;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;
import xyz.acrylicstyle.util.serialization.codec.Codec;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class RegionFile {
    private static final Path WORLD_CONTAINER = Bukkit.getWorldContainer().toPath();
    public static final Codec<RegionFile> CODEC =
            Codec.<RegionFile>builder()
                    .group(
                            Codec.STRING.fieldOf("world").getter(RegionFile::getWorld),
                            Codec.INT.fieldOf("x").getter(RegionFile::getRegionX),
                            Codec.INT.fieldOf("z").getter(RegionFile::getRegionZ),
                            CodecMap.of(Codec.LONG, BaseElectronicsBlockData.CODEC).fieldOf("states").getter(f -> f.states)
                    ).build(RegionFile::new);
    private final String world;
    private final int x;
    private final int z;
    private final Map<Long, BaseElectronicsBlockData<?>> states;
    private boolean dirty = false;

    private RegionFile(@NotNull String worldName, int x, int z, @NotNull Map<Long, BaseElectronicsBlockData<?>> states) {
        this.world = Objects.requireNonNull(worldName, "worldName");
        this.x = x;
        this.z = z;
        this.states = Objects.requireNonNull(states, "states");
    }

    public @NotNull String getWorld() {
        return world;
    }

    public int getRegionX() {
        return x;
    }

    public int getRegionZ() {
        return z;
    }

    public boolean contains(@NotNull Location location) {
        if (location.getWorld().getName().equals(world)) {
            return RegionFile.getRegionPos(location.getBlockX()) == x && RegionFile.getRegionPos(location.getBlockZ()) == z;
        }
        return false;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void markDirty() {
        dirty = true;
    }

    public @Nullable BaseElectronicsBlockData<?> getBlockData(@NotNull Location location) {
        checkWorld(location);
        return states.get(packXYZ(location.getBlockX(), location.getBlockY(), location.getBlockZ()));
    }

    public void setBlockData(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> blockData) {
        Objects.requireNonNull(blockData, "blockData");
        checkWorld(location);
        states.put(packXYZ(location.getBlockX(), location.getBlockY(), location.getBlockZ()), blockData);
        markDirty();
    }

    public void removeBlockData(@NotNull Location location) {
        checkWorld(location);
        BaseElectronicsBlockData<?> blockData = states.remove(packXYZ(location.getBlockX(), location.getBlockY(), location.getBlockZ()));
        if (blockData != null) {
            blockData.getBlock().onRemove(location, blockData);
        }
        markDirty();
    }

    public @NotNull @UnmodifiableView Map<Long, BaseElectronicsBlockData<?>> getStatesCopy() {
        return Map.copyOf(states);
    }

    public @NotNull Path getRegionFilePath() {
        return getRegionFilePath(world, x, z);
    }

    public void save() throws IOException {
        if (isDirty()) {
            Path path = getRegionFilePath();
            Path writingPath = path.getParent().resolve(path.getFileName() + ".tmp");
            Files.createDirectories(path.getParent());
            Files.write(writingPath, ExtraCodecs.encodeToBytes(CODEC, this));
            Files.move(writingPath, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public String toString() {
        return String.format("RegionFile{world=%s, x=%d, z=%d}", world, x, z);
    }

    private void checkWorld(@NotNull Location location) {
        if (location.getWorld() == null) {
            return; // trust caller
        }
        if (!location.getWorld().getName().equals(world)) {
            throw new IllegalArgumentException("location.getWorld().getName() != world");
        }
    }

    public static @NotNull Path getElectronicsRegionPath(@NotNull String worldName) {
        return WORLD_CONTAINER.resolve(worldName).resolve("electronics_region");
    }

    public static @NotNull Path getRegionFilePath(@NotNull String worldName, int x, int z) {
        return getElectronicsRegionPath(worldName).resolve(String.format("%d.%d.dat", x, z));
    }

    private static final int REGION_BITS = 9;
    private static final int REGION_MASK = (1 << REGION_BITS) - 1;
    private static final int Y_SHIFT = 2 * REGION_BITS;

    public static int getRegionPos(int i) {
        return i >> REGION_BITS;
    }

    /** Packs signed Y and the X/Z offsets within a region. */
    public static long packXYZ(int x, int y, int z) {
        long localX = x & REGION_MASK;
        long localZ = z & REGION_MASK;
        return ((long) y << Y_SHIFT) | (localX << REGION_BITS) | localZ;
    }

    /** Returns the X offset within the region (0 to 511). */
    public static int unpackX(long packed) {
        return (int) ((packed >>> REGION_BITS) & REGION_MASK);
    }

    public static int unpackY(long packed) {
        return (int) (packed >> Y_SHIFT);
    }

    /** Returns the Z offset within the region (0 to 511). */
    public static int unpackZ(long packed) {
        return (int) (packed & REGION_MASK);
    }

    public static @NotNull RegionFile create(@NotNull String worldName, int regionX, int regionZ) {
        return new RegionFile(worldName, regionX, regionZ, new HashMap<>());
    }

    public static @NotNull RegionFile load(@NotNull Path path) throws IOException {
        byte[] data = Files.readAllBytes(path);
        return ExtraCodecs.decodeFromBytes(RegionFile.CODEC, data);
    }
}
