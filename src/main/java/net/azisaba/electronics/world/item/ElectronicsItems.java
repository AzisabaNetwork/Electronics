package net.azisaba.electronics.world.item;

import org.bukkit.Material;

import net.azisaba.electronics.Identifiers;
import net.azisaba.electronics.Registries;
import net.azisaba.electronics.world.block.ElectronicsBlocks;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ElectronicsItems {
    public static final BlockItem GENERATOR = register(new BlockItem(ElectronicsBlocks.GENERATOR));
    public static final BlockItem MICROWAVE = register(new BlockItem(ElectronicsBlocks.MICROWAVE));
    public static final BlockItem CRUSHER = register(new BlockItem(ElectronicsBlocks.CRUSHER));
    public static final BlockItem ELECTRIC_FURNACE = register(new BlockItem(ElectronicsBlocks.ELECTRIC_FURNACE));
    public static final MachineUpgradeItem OVERCLOCKER_UPGRADE = register(new MachineUpgradeItem("overclocker_upgrade"));
    public static final MachineUpgradeItem AUTO_PROCESSING_UPGRADE = register(new MachineUpgradeItem("auto_processing_upgrade"));
    public static final MetalDustItem IRON_DUST = register(new MetalDustItem("iron_dust", Material.IRON_INGOT));
    public static final MetalDustItem COPPER_DUST = register(new MetalDustItem("copper_dust", Material.COPPER_INGOT));
    public static final MetalDustItem GOLD_DUST = register(new MetalDustItem("gold_dust", Material.GOLD_INGOT));
    public static final BlockItem BASIC_ENERGY_CUBE = register(new BlockItem(ElectronicsBlocks.BASIC_ENERGY_CUBE));
    public static final BlockItem ADVANCED_ENERGY_CUBE = register(new BlockItem(ElectronicsBlocks.ADVANCED_ENERGY_CUBE));
    public static final EnergyCubeUpgradeKitItem ADVANCED_ENERGY_CUBE_UPGRADE_KIT = register(new EnergyCubeUpgradeKitItem(
            "advanced_energy_cube_upgrade_kit", ElectronicsBlocks.BASIC_ENERGY_CUBE, ElectronicsBlocks.ADVANCED_ENERGY_CUBE));
    public static final BlockItem VOID_LIQUID_PUMP = register(new BlockItem(ElectronicsBlocks.VOID_LIQUID_PUMP));
    public static final WrenchItem WRENCH = register(new WrenchItem());
    public static final BlockItem REDSTONE_INFUSER = register(new BlockItem(ElectronicsBlocks.REDSTONE_INFUSER));
    public static final GenericIngredientItem RED_DIAMOND = register(new GenericIngredientItem("red_diamond", Material.DIAMOND));

    public static <I extends ElectronicsItem> I register(@NotNull I item) {
        Registries.ITEM.register(item);
        return item;
    }

    public static @Nullable ElectronicsItem resolveItem(@NotNull ItemStack stack) {
        String name = stack.getPersistentDataContainer().get(Identifiers.ITEM_TYPE, PersistentDataType.STRING);
        if (name == null) return null;
        return Registries.ITEM.get(name);
    }

    public static void bootstrap() {}
}
