package net.azisaba.electronics.world.item;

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
    public static final BlockItem BASIC_ENERGY_CUBE = register(new BlockItem(ElectronicsBlocks.BASIC_ENERGY_CUBE));
    public static final BlockItem VOID_LIQUID_PUMP = register(new BlockItem(ElectronicsBlocks.VOID_LIQUID_PUMP));
    public static final WrenchItem WRENCH = register(new WrenchItem());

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
