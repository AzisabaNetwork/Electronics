package net.azisaba.electronics.world.block;

import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
import net.azisaba.electronics.world.item.ElectronicsItems;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.Map;

public final class CrusherBlock extends PoweredProcessingBlock {
    public static final ItemStackKey INPUT = new ItemStackKey("crusher_input");
    public static final ItemStackKey OUTPUT = new ItemStackKey("crusher_output");
    public static final IntegerKey PROGRESS = new IntegerKey("crusher_progress");
    public static final int ENERGY_COST = 2400;
    private final Map<Material, ItemStack> dust = new EnumMap<>(Material.class);

    public CrusherBlock(String name, BlockProperties properties) {
        super(name, properties, INPUT, OUTPUT, PROGRESS, ENERGY_COST);
    }

    public static boolean accepts(ItemStack item) {
        return item != null && !item.isEmpty() && switch (item.getType()) {
            case RAW_IRON, RAW_COPPER, RAW_GOLD -> true;
            default -> false;
        };
    }

    public static void setInput(BaseElectronicsBlockData<?> data, ItemStack item) {
        ((CrusherBlock) data.getBlock()).changeInput(data, item);
    }

    @Override
    protected ItemStack resultFor(ItemStack input) {
        if (!accepts(input)) return null;
        return dust.computeIfAbsent(input.getType(), material -> switch (material) {
            case RAW_IRON -> ElectronicsItems.IRON_DUST.defaultItemStack().asQuantity(2);
            case RAW_COPPER -> ElectronicsItems.COPPER_DUST.defaultItemStack().asQuantity(2);
            case RAW_GOLD -> ElectronicsItems.GOLD_DUST.defaultItemStack().asQuantity(2);
            default -> throw new IllegalArgumentException("Unsupported raw metal: " + material);
        });
    }
}
