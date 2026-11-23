package net.azisaba.electronics.world.block.state;

import net.azisaba.electronics.Registries;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public class BlockDataTypes {
    public static final Codec<ElectronicsBlockData> SIMPLE = ElectronicsBlockData.CODEC;

    public static void bootstrap() {
        Registries.BLOCK_DATA_TYPE.register("simple", SIMPLE);
    }
}
