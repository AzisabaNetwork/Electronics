package net.azisaba.electronics.world.block;

import net.azisaba.electronics.Registries;
import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

import java.util.function.BiFunction;

public class ElectronicsBlocks {
    public static final Codec<ElectronicsBlock> CODEC = Registries.BLOCK.byNameCodec();
    public static final GeneratorBlock GENERATOR = register("generator", GeneratorBlock::new, BlockProperties.builder().swingHandOnInteract(true).build());
    public static final MicrowaveBlock MICROWAVE = register("microwave", MicrowaveBlock::new, BlockProperties.builder().swingHandOnInteract(true).build());
    public static final CrusherBlock CRUSHER = register("crusher", CrusherBlock::new, BlockProperties.builder().swingHandOnInteract(true).build());
    public static final ElectricFurnaceBlock ELECTRIC_FURNACE = register("electric_furnace", ElectricFurnaceBlock::new,
            BlockProperties.builder().swingHandOnInteract(true).build());
    public static final EnergyCubeBlock BASIC_ENERGY_CUBE = register("basic_energy_cube", EnergyCubeBlock.Tier.BASIC::create, BlockProperties.builder().swingHandOnInteract(true).build());
    public static final EnergyCubeBlock ADVANCED_ENERGY_CUBE = register("advanced_energy_cube", EnergyCubeBlock.Tier.ADVANCED::create, BlockProperties.builder().swingHandOnInteract(true).build());
    public static final VoidLiquidPumpBlock VOID_LIQUID_PUMP = register("void_liquid_pump", VoidLiquidPumpBlock::new, BlockProperties.builder().build());
    public static final RedstoneInfuserBlock REDSTONE_INFUSER = register("redstone_infuser", RedstoneInfuserBlock::new, BlockProperties.builder().swingHandOnInteract(true).build());

    public static <T extends ElectronicsBlock> T register(@NotNull String name, @NotNull BiFunction<String, BlockProperties, T> blockSupplier, @NotNull BlockProperties properties) {
        T block = blockSupplier.apply(name, properties);
        Registries.BLOCK.register(block);
        return block;
    }

    public static void bootstrap() {}
}
