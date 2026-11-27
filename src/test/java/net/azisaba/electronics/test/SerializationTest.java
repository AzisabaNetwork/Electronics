package net.azisaba.electronics.test;

import net.azisaba.electronics.serialization.codec.ExtraCodecs;
import net.azisaba.electronics.world.block.ElectronicsBlocks;
import net.azisaba.electronics.world.block.MicrowaveBlock;
import net.azisaba.electronics.world.block.state.BlockDataBaseProperties;
import net.azisaba.electronics.world.block.state.ElectronicsBlockData;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import net.azisaba.electronics.Registries;
import net.azisaba.electronics.binarytag.CompoundTag;
import net.azisaba.electronics.binarytag.StringTag;
import net.azisaba.electronics.binarytag.Tag;
import net.azisaba.electronics.world.block.BasicEnergyCubeBlock;
import net.azisaba.electronics.world.block.GeneratorBlock;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.BlockDataKey;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import xyz.acrylicstyle.util.serialization.decoder.ListValueDecoder;
import xyz.acrylicstyle.util.serialization.encoder.ListValueEncoder;

import java.util.Map;

public class SerializationTest {
    @BeforeAll
    public static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Registries.bootstrap();
    }

    @Test
    public void testBlockDataKeysSurviveSerialization() {
        Map<BlockDataKey<?>, Object> properties = Map.of(
                GeneratorBlock.BURN_TIME, 80,
                GeneratorBlock.TOTAL_BURN_TIME, 160,
                GeneratorBlock.STORED_ENERGY, 1200,
                BasicEnergyCubeBlock.OUTPUT_FACE, BlockFace.UP
        );

        var codec = BaseElectronicsBlockData.PROPERTIES_CODEC;
        ListValueEncoder encoder = new ListValueEncoder();
        codec.encode(properties, encoder);
        var decoded = codec.decode(new ListValueDecoder(encoder.getList(), true));

        Assertions.assertEquals(properties, decoded);

        ListValueEncoder fuelKey = new ListValueEncoder();
        BlockDataKey.CODEC.encode(GeneratorBlock.FUEL, fuelKey);
        Assertions.assertEquals(GeneratorBlock.FUEL,
                BlockDataKey.CODEC.decode(new ListValueDecoder(fuelKey.getList(), true)));
    }

    @Test
    public void testMicrowaveResumesSavedOreCycle() {
        var data = new ElectronicsBlockData(new BlockDataBaseProperties("microwave", 0, 64, 0));
        var microwave = ElectronicsBlocks.MICROWAVE;
        var input = microwave.createEnergyInput(null, data);
        data.setData(MicrowaveBlock.INPUT, ItemStack.of(Material.COBBLESTONE));
        Assertions.assertEquals(MicrowaveBlock.StartResult.UNSUPPORTED, MicrowaveBlock.start(data));
        Assertions.assertEquals(0, input.applyAsInt(20));

        data.setData(MicrowaveBlock.INPUT, ItemStack.of(Material.RAW_IRON, 2));
        Assertions.assertEquals(MicrowaveBlock.StartResult.STARTED, MicrowaveBlock.start(data));
        Assertions.assertEquals(MicrowaveBlock.StartResult.BUSY, MicrowaveBlock.start(data));
        for (int tick = 0; tick < 9; tick++) {
            Assertions.assertEquals(20, input.applyAsInt(20));
        }
        Assertions.assertEquals(0, input.applyAsInt(0));
        Assertions.assertEquals(180, data.getData(MicrowaveBlock.PROGRESS));

        // The unit test boots registries without a Bukkit server for item serialization.
        ItemStack ore = data.removeData(MicrowaveBlock.INPUT);
        var encoded = ExtraCodecs.encodeToBytes(ElectronicsBlockData.CODEC, data);
        var restored = ExtraCodecs.decodeFromBytes(ElectronicsBlockData.CODEC, encoded);
        restored.setData(MicrowaveBlock.INPUT, ore);
        var resumed = microwave.createEnergyInput(null, restored);
        Assertions.assertEquals(20, resumed.applyAsInt(20));
        Assertions.assertEquals(0, resumed.applyAsInt(20));
        Assertions.assertEquals(200, restored.getData(MicrowaveBlock.PROGRESS));
    }

    @Test
    public void testTagSerialization() {
        CompoundTag tag = new CompoundTag();
        tag.put("test1", StringTag.of("First Hello world!"));
        tag.put("test2", StringTag.of("Second Hello world!"));
        tag.put("test3", StringTag.of("Third Hello world!"));
        System.out.println("Encoding tag: " + tag);

        ListValueEncoder encoder = new ListValueEncoder();
        Tag.CODEC.encode(tag, encoder);

        System.out.println("Encoded tag: " + encoder.getList());

        Tag decoded = Tag.CODEC.decode(new ListValueDecoder(encoder.getList(), true));
        CompoundTag decodedCompoundTag = Assertions.assertInstanceOf(CompoundTag.class, decoded);
        Assertions.assertEquals(tag, decodedCompoundTag);
        System.out.println("Decoded tag: " + decodedCompoundTag);
    }
}
