package net.azisaba.electronics.test;

import net.azisaba.electronics.world.block.CrusherBlock;
import net.azisaba.electronics.world.block.MachineUpgrades;
import net.azisaba.electronics.world.item.ElectronicsItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.inventory.RecipeChoice;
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
import net.azisaba.electronics.world.block.EnergyCubeBlock;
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
        CraftRegistry.setMinecraftRegistry(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
        Registries.bootstrap();
    }

    @Test
    public void testBlockDataKeysSurviveSerialization() {
        Map<BlockDataKey<?>, Object> properties = Map.of(
                GeneratorBlock.BURN_TIME, 80,
                GeneratorBlock.TOTAL_BURN_TIME, 160,
                GeneratorBlock.STORED_ENERGY, 1200,
                EnergyCubeBlock.OUTPUT_FACE, BlockFace.UP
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
    public void testCrusherPowerAndOutputCapacity() {
        var crusher = ElectronicsBlocks.CRUSHER;
        var data = new ElectronicsBlockData(new BlockDataBaseProperties("crusher", 0, 64, 0));
        var power = crusher.createEnergyInput(null, data);
        Assertions.assertEquals(0, power.applyAsInt(20));
        Assertions.assertFalse(CrusherBlock.accepts(ItemStack.of(Material.IRON_ORE)));
        for (Material material : new Material[]{Material.RAW_IRON, Material.RAW_COPPER, Material.RAW_GOLD}) {
            Assertions.assertTrue(CrusherBlock.accepts(ItemStack.of(material)));
        }

        var ore = ItemStack.of(Material.RAW_IRON);
        var dust = ElectronicsItems.IRON_DUST.defaultItemStack();
        Assertions.assertSame(ElectronicsItems.IRON_DUST, ElectronicsItems.resolveItem(dust));
        var choice = new RecipeChoice.ExactChoice(dust);
        Assertions.assertTrue(choice.test(dust.asQuantity(2)));
        Assertions.assertFalse(choice.test(ItemStack.of(dust.getType())));
        Assertions.assertFalse(choice.test(ElectronicsItems.COPPER_DUST.defaultItemStack()));

        CrusherBlock.setInput(data, ore);
        data.setData(CrusherBlock.OUTPUT, dust.asQuantity(63));
        Assertions.assertEquals(0, power.applyAsInt(20));
        data.setData(CrusherBlock.OUTPUT, dust.asQuantity(62));
        for (int i = 0; i < 119; i++) {
            Assertions.assertEquals(20, power.applyAsInt(20));
        }
        Assertions.assertEquals(0, power.applyAsInt(0));
        Assertions.assertEquals(2380, data.getData(CrusherBlock.PROGRESS));
        CrusherBlock.setInput(data, ore.asQuantity(2));
        Assertions.assertEquals(20, power.applyAsInt(20));
        Assertions.assertEquals(0, power.applyAsInt(20));
        Assertions.assertEquals(CrusherBlock.ENERGY_COST, data.getData(CrusherBlock.PROGRESS));
        CrusherBlock.setInput(data, ItemStack.of(Material.RAW_GOLD));
        Assertions.assertNull(data.getData(CrusherBlock.PROGRESS));
        Assertions.assertEquals(0, power.applyAsInt(20));
    }

    @Test
    public void testMachineUpgradesApplyOnNextCycle() {
        var crusher = ElectronicsBlocks.CRUSHER;
        var data = new ElectronicsBlockData(new BlockDataBaseProperties("crusher", 0, 64, 0));
        CrusherBlock.setInput(data, ItemStack.of(Material.RAW_IRON));
        data.setData(MachineUpgrades.OVERCLOCKERS, 2);
        Assertions.assertEquals(30, crusher.energyInputLimit(data));
        var power = crusher.createEnergyInput(null, data);
        Assertions.assertEquals(30, power.applyAsInt(30));
        data.removeData(MachineUpgrades.OVERCLOCKERS);
        Assertions.assertEquals(30, crusher.energyInputLimit(data));
        for (int i = 1; i < 80; i++) Assertions.assertEquals(30, power.applyAsInt(30));
        Assertions.assertEquals(2400, data.getData(CrusherBlock.PROGRESS));
        Assertions.assertEquals(0, power.applyAsInt(30));
        CrusherBlock.setInput(data, null);
        data.setData(MachineUpgrades.OVERCLOCKERS, 1);
        Assertions.assertEquals(25, crusher.energyInputLimit(data));
        data.removeData(MachineUpgrades.OVERCLOCKERS);
        Assertions.assertEquals(20, crusher.energyInputLimit(data));
    }

    @Test
    public void testMicrowaveDoesNotAutomaticallyHeatOre() {
        var microwave = ElectronicsBlocks.MICROWAVE;
        var data = new ElectronicsBlockData(new BlockDataBaseProperties("microwave", 0, 64, 0));
        data.setData(MicrowaveBlock.INPUT, ItemStack.of(Material.RAW_IRON));
        data.setData(MachineUpgrades.AUTO_PROCESSING, 1);
        data.setData(MachineUpgrades.OVERCLOCKERS, 1);
        Assertions.assertEquals(0, microwave.createEnergyInput(null, data).applyAsInt(30));
        Assertions.assertNull(data.getData(MicrowaveBlock.TARGET));
        Assertions.assertEquals(MicrowaveBlock.StartResult.STARTED, MicrowaveBlock.start(data));
        Assertions.assertEquals(200, data.getData(MicrowaveBlock.TARGET));
        data.removeData(MachineUpgrades.OVERCLOCKERS);
        Assertions.assertEquals(25, microwave.energyInputLimit(data));
    }

    @Test
    public void testEnergyCubeUpgradePreservesExistingState() {
        var data = new ElectronicsBlockData(new BlockDataBaseProperties("basic_energy_cube", -7, 64, 21));
        data.setData(EnergyCubeBlock.STORED_ENERGY, 475_000);
        data.setData(EnergyCubeBlock.OUTPUT_FACE, BlockFace.WEST);

        var upgraded = data.withOwnerBlock(ElectronicsBlocks.ADVANCED_ENERGY_CUBE.getName());
        var restored = ExtraCodecs.decodeFromBytes(ElectronicsBlockData.CODEC,
                ExtraCodecs.encodeToBytes(ElectronicsBlockData.CODEC, upgraded));
        Assertions.assertEquals(new BlockDataBaseProperties("advanced_energy_cube", -7, 64, 21),
                restored.getBaseProperties());
        Assertions.assertSame(ElectronicsBlocks.ADVANCED_ENERGY_CUBE, restored.getBlock());
        Assertions.assertEquals(475_000, restored.getData(EnergyCubeBlock.STORED_ENERGY));
        Assertions.assertEquals(BlockFace.WEST, restored.getData(EnergyCubeBlock.OUTPUT_FACE));
        upgraded.setData(EnergyCubeBlock.STORED_ENERGY, 500_000);
        Assertions.assertEquals(475_000, data.getData(EnergyCubeBlock.STORED_ENERGY));
    }

    @Test
    public void testMicrowaveCanTakeItemsWhileHeating() {
        var data = new ElectronicsBlockData(new BlockDataBaseProperties("microwave", 0, 64, 0));
        var ore = ItemStack.of(Material.RAW_IRON, 2);
        MicrowaveBlock.changeInput(data, ore);
        Assertions.assertEquals(MicrowaveBlock.StartResult.STARTED, MicrowaveBlock.start(data));
        var power = ElectronicsBlocks.MICROWAVE.createEnergyInput(null, data);
        Assertions.assertEquals(20, power.applyAsInt(20));

        MicrowaveBlock.changeInput(data, ore.asOne());
        Assertions.assertEquals(20, data.getData(MicrowaveBlock.PROGRESS));
        Assertions.assertEquals(200, data.getData(MicrowaveBlock.TARGET));

        MicrowaveBlock.changeInput(data, null);
        Assertions.assertNull(data.getData(MicrowaveBlock.INPUT));
        Assertions.assertNull(data.getData(MicrowaveBlock.TARGET));
        Assertions.assertNull(data.getData(MicrowaveBlock.PROGRESS));
        Assertions.assertEquals(0, power.applyAsInt(20));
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
