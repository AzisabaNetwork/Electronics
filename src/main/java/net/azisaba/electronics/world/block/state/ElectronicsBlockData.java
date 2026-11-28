package net.azisaba.electronics.world.block.state;

import net.azisaba.electronics.world.block.state.key.BlockDataKey;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

import java.util.HashMap;
import java.util.Map;

public class ElectronicsBlockData extends BaseElectronicsBlockData<ElectronicsBlockData> {
    public static final Codec<ElectronicsBlockData> CODEC =
            Codec.<ElectronicsBlockData>builder()
                    .group(BlockDataBaseProperties.CODEC.fieldOf("baseProperties").getter(BaseElectronicsBlockData::getBaseProperties),
                            PROPERTIES_CODEC.fieldOf("data").getter(BaseElectronicsBlockData::getRawDataCopy))
                    .build(ElectronicsBlockData::new);

    private ElectronicsBlockData(@NotNull BlockDataBaseProperties baseProperties, @NotNull Map<BlockDataKey<?>, Object> data) {
        super(baseProperties, data);
    }

    public ElectronicsBlockData(@NotNull BlockDataBaseProperties baseProperties) {
        super(baseProperties, new HashMap<>());
    }

    public @NotNull ElectronicsBlockData withOwnerBlock(@NotNull String blockId) {
        var position = getBaseProperties();
        return new ElectronicsBlockData(new BlockDataBaseProperties(blockId, position.x(), position.y(), position.z()),
                new HashMap<>(getRawDataCopy()));
    }

    @Override
    public @NotNull String getName() {
        return "simple";
    }

    @Override
    public @NotNull Codec<ElectronicsBlockData> codec() {
        return CODEC;
    }
}
