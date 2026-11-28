package net.azisaba.electronics.world.block;

import net.azisaba.electronics.util.ItemStackUtils;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.RegionFile;
import net.azisaba.electronics.world.block.display.BlockDisplay;
import net.azisaba.electronics.world.block.state.BaseElectronicsBlockData;
import net.azisaba.electronics.world.block.state.key.IntegerKey;
import net.azisaba.electronics.world.block.state.key.ItemStackKey;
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
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.IntUnaryOperator;

public abstract class PoweredMultiInputProcessingBlock extends ElectronicsBlock implements EnergyConsumer {
    private static final int HOPPER_INTERVAL = 8;
    private final ItemStackKey primaryInput;
    private final ItemStackKey secondaryInput;
    private final ItemStackKey output;
    private final IntegerKey progress;
    private final Key model;
    private final BlockDisplay display;

    protected PoweredMultiInputProcessingBlock(String name, BlockProperties properties,
                                               ItemStackKey primaryInput, ItemStackKey secondaryInput,
                                               ItemStackKey output, IntegerKey progress) {
        super(name, properties);
        this.primaryInput = primaryInput;
        this.secondaryInput = secondaryInput;
        this.output = output;
        this.progress = progress;
        this.model = Key.key("electronics", name);
        this.display = BlockDisplay.simple(defaultItemStack());
    }

    public final ItemStackKey primaryInputKey() {
        return primaryInput;
    }

    public final ItemStackKey secondaryInputKey() {
        return secondaryInput;
    }

    public final ItemStackKey outputKey() {
        return output;
    }

    public final int progress(BaseElectronicsBlockData<?> data) {
        return data.getDataOrDefault(progress, 0);
    }

    public final int energyCost(@NotNull BaseElectronicsBlockData<?> data) {
        return energyCost(data.getData(this.primaryInput), data.getData(this.secondaryInput));
    }

    protected abstract int energyCost(@Nullable ItemStack primaryInput, @Nullable ItemStack secondaryInput);

    protected abstract ItemStack resultFor(@Nullable ItemStack primaryInput, @Nullable ItemStack secondaryInput);

    public final void changeInput(@NotNull ItemStackKey inputKey, BaseElectronicsBlockData<?> data, ItemStack item) {
        ItemStack previous = data.getData(inputKey);
        if (item == null || item.isEmpty()) {
            data.removeData(inputKey);
        } else {
            data.setData(inputKey, item.clone());
        }
        if (previous == null || item == null || item.isEmpty() || !previous.isSimilar(item)) {
            data.removeData(this.progress);
            data.removeData(MachineUpgrades.CYCLE_OVERCLOCKERS);
        }
    }

    private static boolean fits(ItemStack output, ItemStack result) {
        return result != null && !result.isEmpty() && result.getAmount() <= result.getMaxStackSize()
                && (output == null || (output.isSimilar(result)
                && output.getAmount() <= result.getMaxStackSize() - result.getAmount()));
    }

    @Override
    public int energyInputLimit() {
        return 20;
    }

    private int effectiveOverclockers(BaseElectronicsBlockData<?> data) {
        return data.getDataOrDefault(this.progress, 0) > 0
                ? MachineUpgrades.cycleOverclockers(data) : MachineUpgrades.overclockers(data);
    }

    @Override
    public int energyInputLimit(BaseElectronicsBlockData<?> data) {
        return MachineUpgrades.inputLimit(energyInputLimit(), effectiveOverclockers(data));
    }

    @Override
    public boolean canInput(BaseElectronicsBlockData<?> data, BlockFace face) {
        int cost = energyCost(data);
        if (cost <= 0) return false;
        return data.getDataOrDefault(this.progress, 0) < cost
                && fits(data.getData(this.output), resultFor(data.getData(this.primaryInput), data.getData(this.secondaryInput)));
    }

    @Override
    public IntUnaryOperator createEnergyInput(World world, BaseElectronicsBlockData<?> data) {
        return offered -> {
            int cost = energyCost(data);
            if (cost <= 0 || offered <= 0 || !canInput(data, BlockFace.SELF)) return 0;
            int progress = data.getDataOrDefault(this.progress, 0);
            int used = Math.min(offered, cost - progress);
            if (progress == 0) data.setData(MachineUpgrades.CYCLE_OVERCLOCKERS, MachineUpgrades.overclockers(data));
            data.setData(this.progress, progress + used);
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
        int cost = energyCost(data);
        if (cost > 0 && data.getDataOrDefault(this.progress, 0) >= cost) {
            ItemStack primaryInput = data.getData(this.primaryInput);
            ItemStack secondaryInput = data.getData(this.secondaryInput);
            ItemStack output = data.getData(this.output);
            ItemStack result = resultFor(primaryInput, secondaryInput);
            if (fits(output, result)) {
                if (primaryInput != null) {
                    changeInput(this.primaryInput, data, primaryInput.getAmount() == 1 ? null : primaryInput.asQuantity(primaryInput.getAmount() - 1));
                }
                if (secondaryInput != null) {
                    changeInput(this.secondaryInput, data, secondaryInput.getAmount() == 1 ? null : secondaryInput.asQuantity(secondaryInput.getAmount() - 1));
                }
                data.setData(this.output, result.asQuantity(result.getAmount() + (output == null ? 0 : output.getAmount())));
                data.removeData(this.progress);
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

    private void moveHopperItems(RegionFile region, Location location, BaseElectronicsBlockData<?> data) {
        Block machine = location.getBlock();
        Block above = machine.getRelative(BlockFace.UP);
        Block below = machine.getRelative(BlockFace.DOWN);
        Inventory upper = hopperInventory(above, true);
        Inventory lower = hopperInventory(below, false);

        if (lower != null && data.getData(this.output) != null) {
            ItemStack output = data.getData(this.output).clone();
            ItemStack single = output.asOne();
            if (hasRoom(lower, single) && permitMove(data, lower, single, false)
                    && region.getBlockData(location) == data && Objects.equals(data.getData(this.output), output)) {
                Inventory destination = hopperInventory(below, false);
                if (destination != null && destination.addItem(single).isEmpty()) {
                    if (output.getAmount() == 1) {
                        data.removeData(this.output);
                    } else {
                        data.setData(this.output, output.asQuantity(output.getAmount() - 1));
                    }
                    region.markDirty();
                }
            }
        }

        if (upper == null || region.getBlockData(location) != data) return;
        ItemStack input = data.getData(this.primaryInput);
        if (input != null) input = input.clone();
        for (int slot = 0; slot < upper.getSize(); slot++) {
            ItemStack source = upper.getItem(slot);
            if (source == null || source.isEmpty() || (input != null
                    && (!source.isSimilar(input) || input.getAmount() >= input.getMaxStackSize()))) continue;
            ItemStack original = source.clone();
            if (permitMove(data, upper, original.asOne(), true)
                    && region.getBlockData(location) == data && Objects.equals(data.getData(this.primaryInput), input)) {
                Inventory origin = hopperInventory(above, true);
                if (origin != null && Objects.equals(origin.getItem(slot), original)) {
                    origin.setItem(slot, original.getAmount() == 1 ? null : original.asQuantity(original.getAmount() - 1));
                    changeInput(this.primaryInput, data, original.asQuantity(1 + (input == null ? 0 : input.getAmount())));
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

    private boolean permitMove(BaseElectronicsBlockData<?> data, Inventory hopper, ItemStack item, boolean input) {
        Inventory machine = Bukkit.createInventory(null, 9);
        ItemStack stack = data.getData(input ? this.primaryInput : this.output);
        if (stack != null) machine.setItem(0, stack.clone());
        var event = new InventoryMoveItemEvent(input ? hopper : machine, item.clone(), input ? machine : hopper, input);
        Bukkit.getPluginManager().callEvent(event);
        return !event.isCancelled() && item.equals(event.getItem());
    }

    @Override
    protected @NotNull InteractResult interactWithoutItem(@NotNull BlockInteractData data) {
        data.electronics().openPoweredProcessingMenu(data);
        return InteractResult.SUCCESS;
    }

    @Override
    public void onRemove(@NotNull Location location, @NotNull BaseElectronicsBlockData<?> data) {
        MachineUpgrades.drop(location, data);
        drop(location, data.removeData(this.primaryInput));
        drop(location, data.removeData(this.secondaryInput));
        drop(location, data.removeData(this.output));
    }

    private static void drop(Location location, ItemStack item) {
        if (item != null && !item.isEmpty()) location.getWorld().dropItemNaturally(location.toCenterLocation(), item);
    }

    @Override
    public @NotNull BlockDisplay getBlockDisplay() {
        return display;
    }

    @Override
    public final @NotNull ItemStack defaultItemStack() {
        return ItemStackUtils.builder(Material.IRON_BLOCK).itemModel(model).build();
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.electronics." + getName());
    }
}
