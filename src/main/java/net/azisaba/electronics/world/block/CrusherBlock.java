package net.azisaba.electronics.world.block;

import net.azisaba.electronics.util.ItemStackUtils;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
import net.azisaba.electronics.world.item.ElectronicsItems;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Hopper;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntUnaryOperator;

public final class CrusherBlock extends ElectronicsBlock implements EnergyConsumer {
    public static final ItemStackKey INPUT = new ItemStackKey("crusher_input");
    public static final ItemStackKey OUTPUT = new ItemStackKey("crusher_output");
    public static final IntegerKey PROGRESS = new IntegerKey("crusher_progress");
    public static final int ENERGY_COST = 2400;
    private static final int HOPPER_INTERVAL = 8;
    private static final Key MODEL = Key.key("electronics", "crusher");
    private static final BlockDisplay DISPLAY = BlockDisplay.simple(
            ItemStackUtils.builder(Material.IRON_BLOCK).itemModel(MODEL).build());
    private static final Map<Material, ItemStack> DUST = new EnumMap<>(Material.class);

    public CrusherBlock(String name, BlockProperties properties) {
        super(name, properties);
    }

    public static boolean accepts(ItemStack item) {
        return item != null && !item.isEmpty() && switch (item.getType()) {
            case RAW_IRON, RAW_COPPER, RAW_GOLD -> true;
            default -> false;
        };
    }

    public static void setInput(BaseElectronicsBlockData<?> data, ItemStack item) {
        ItemStack previous = data.getData(INPUT);
        if (item == null || item.isEmpty()) {
            data.removeData(INPUT);
        } else {
            data.setData(INPUT, item.clone());
        }
        if (previous == null || item == null || item.isEmpty() || !previous.isSimilar(item)) {
            data.removeData(PROGRESS);
            data.removeData(MachineUpgrades.CYCLE_OVERCLOCKERS);
        }
    }

    private static ItemStack matchingDust(ItemStack input) {
        if (!accepts(input)) return null;
        return DUST.computeIfAbsent(input.getType(), material -> switch (material) {
            case RAW_IRON -> ElectronicsItems.IRON_DUST.defaultItemStack();
            case RAW_COPPER -> ElectronicsItems.COPPER_DUST.defaultItemStack();
            case RAW_GOLD -> ElectronicsItems.GOLD_DUST.defaultItemStack();
            default -> throw new IllegalArgumentException("Unsupported raw metal: " + material);
        });
    }

    private static boolean fits(ItemStack output, ItemStack dust) {
        return dust != null && (output == null
                || (output.isSimilar(dust) && output.getAmount() <= dust.getMaxStackSize() - 2));
    }

    @Override
    public int energyInputLimit() {
        return 20;
    }

    private static int effectiveOverclockers(BaseElectronicsBlockData<?> data) {
        return data.getDataOrDefault(PROGRESS, 0) > 0
                ? MachineUpgrades.cycleOverclockers(data) : MachineUpgrades.overclockers(data);
    }

    @Override
    public int energyInputLimit(BaseElectronicsBlockData<?> data) {
        return MachineUpgrades.inputLimit(energyInputLimit(), effectiveOverclockers(data));
    }

    @Override
    public boolean canInput(BaseElectronicsBlockData<?> data, BlockFace face) {
        return data.getDataOrDefault(PROGRESS, 0) < ENERGY_COST
                && fits(data.getData(OUTPUT), matchingDust(data.getData(INPUT)));
    }

    @Override
    public IntUnaryOperator createEnergyInput(World world, BaseElectronicsBlockData<?> data) {
        return offered -> {
            if (offered <= 0 || !canInput(data, BlockFace.SELF)) return 0;
            int progress = data.getDataOrDefault(PROGRESS, 0);
            int used = Math.min(offered, ENERGY_COST - progress);
            if (progress == 0) data.setData(MachineUpgrades.CYCLE_OVERCLOCKERS, MachineUpgrades.overclockers(data));
            data.setData(PROGRESS, progress + used);
            return used;
        };
    }

    @Override
    public IntUnaryOperator createEnergyInput(World world, RegionFile region, BaseElectronicsBlockData<?> data) {
        var input = createEnergyInput(world, data);
        return offered -> {
            int used = input.applyAsInt(offered);
            if (used > 0) region.markDirty();
            return used;
        };
    }

    @Override
    public void tick(@NotNull RegionFile region, @NotNull World world, @NotNull BaseElectronicsBlockData<?> data) {
        if (data.getDataOrDefault(PROGRESS, 0) >= ENERGY_COST) {
            ItemStack input = data.getData(INPUT);
            ItemStack output = data.getData(OUTPUT);
            ItemStack dust = matchingDust(input);
            if (fits(output, dust)) {
                setInput(data, input.getAmount() == 1 ? null : input.asQuantity(input.getAmount() - 1));
                data.setData(OUTPUT, dust.asQuantity(2 + (output == null ? 0 : output.getAmount())));
                data.removeData(PROGRESS);
                data.removeData(MachineUpgrades.CYCLE_OVERCLOCKERS);
                region.markDirty();
            }
        }
        if (world.getGameTime() % HOPPER_INTERVAL == 0) {
            var position = data.getBaseProperties();
            Location location = new Location(world, position.x(), position.y(), position.z());
            moveHopperItems(region, location, data);
        }
    }

    private static void moveHopperItems(RegionFile region, Location location, BaseElectronicsBlockData<?> data) {
        Block machine = location.getBlock();
        Block above = machine.getRelative(BlockFace.UP);
        Block below = machine.getRelative(BlockFace.DOWN);
        Inventory upper = hopperInventory(above, true);
        Inventory lower = hopperInventory(below, false);

        if (lower != null && data.getData(OUTPUT) != null) {
            ItemStack output = data.getData(OUTPUT).clone();
            ItemStack single = output.asOne();
            if (hasRoom(lower, single) && permitMove(data, lower, single, false)
                    && region.getBlockData(location) == data && Objects.equals(data.getData(OUTPUT), output)) {
                Inventory destination = hopperInventory(below, false);
                if (destination != null && destination.addItem(single).isEmpty()) {
                    if (output.getAmount() == 1) {
                        data.removeData(OUTPUT);
                    } else {
                        data.setData(OUTPUT, output.asQuantity(output.getAmount() - 1));
                    }
                    region.markDirty();
                }
            }
        }

        if (upper == null || region.getBlockData(location) != data) return;
        ItemStack input = data.getData(INPUT);
        if (input != null) input = input.clone();
        for (int slot = 0; slot < upper.getSize(); slot++) {
            ItemStack source = upper.getItem(slot);
            if (!accepts(source) || (input != null
                    && (!source.isSimilar(input) || input.getAmount() >= input.getMaxStackSize()))) continue;
            ItemStack original = source.clone();
            if (permitMove(data, upper, original.asOne(), true)
                    && region.getBlockData(location) == data && Objects.equals(data.getData(INPUT), input)) {
                Inventory origin = hopperInventory(above, true);
                if (origin != null && Objects.equals(origin.getItem(slot), original)) {
                    origin.setItem(slot, original.getAmount() == 1 ? null : original.asQuantity(original.getAmount() - 1));
                    setInput(data, original.asQuantity(1 + (input == null ? 0 : input.getAmount())));
                    region.markDirty();
                }
            }
            break;
        }
    }

    private static Inventory hopperInventory(Block block, boolean input) {
        World world = block.getWorld();
        if (block.getY() < world.getMinHeight() || block.getY() >= world.getMaxHeight()
                || !world.isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)
                || !(block.getBlockData() instanceof org.bukkit.block.data.type.Hopper facing)
                || !facing.isEnabled() || (input && facing.getFacing() != BlockFace.DOWN)
                || !(block.getState(false) instanceof Hopper hopper)) return null;
        return hopper.getInventory();
    }

    private static boolean hasRoom(Inventory inventory, ItemStack item) {
        int limit = Math.min(inventory.getMaxStackSize(), item.getMaxStackSize());
        for (ItemStack stack : inventory.getStorageContents()) {
            if (stack == null || stack.isEmpty() || (stack.isSimilar(item) && stack.getAmount() < limit)) return true;
        }
        return false;
    }

    private static boolean permitMove(BaseElectronicsBlockData<?> data, Inventory hopper, ItemStack item, boolean input) {
        Inventory machine = Bukkit.createInventory(null, 9);
        ItemStack stack = data.getData(input ? INPUT : OUTPUT);
        if (stack != null) machine.setItem(0, stack.clone());
        var event = new InventoryMoveItemEvent(input ? hopper : machine, item.clone(), input ? machine : hopper, input);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled() && item.equals(event.getItem());
    }

    @Override
    protected @NotNull InteractResult interactWithoutItem(@NotNull BlockInteractData data) {
        data.electronics().openCrusherMenu(data);
        return InteractResult.SUCCESS;
    }

    @Override
    public void onRemove(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> data) {
        MachineUpgrades.drop(location, data);
        drop(location, data.removeData(INPUT));
        drop(location, data.removeData(OUTPUT));
    }

    private static void drop(Location location, ItemStack item) {
        if (item != null && !item.isEmpty()) location.getWorld().dropItemNaturally(location.toCenterLocation(), item);
    }

    @Override
    public @NotNull BlockDisplay getBlockDisplay() {
        return DISPLAY;
    }

    @Override
    public @NotNull ItemStack defaultItemStack() {
        return ItemStackUtils.builder(Material.IRON_BLOCK).itemModel(MODEL).build();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.electronics.crusher");
    }
}
