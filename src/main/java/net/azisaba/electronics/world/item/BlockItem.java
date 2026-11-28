package net.azisaba.electronics.world.item;

import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentTypes;
import net.azisaba.electronics.world.block.ElectronicsBlock;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Objects;

public class BlockItem extends ElectronicsItem {
    private final ElectronicsBlock block;

    public BlockItem(@NotNull ElectronicsBlock block) {
        this.block = Objects.requireNonNull(block, "block");
    }

    public @NotNull ElectronicsBlock getBlock() {
        return block;
    }

    @Override
    public @NotNull String getName() {
        return nameFor(block);
    }

    static @NotNull String nameFor(@NotNull ElectronicsBlock block) {
        return block.getName() + "_item";
    }

    @SuppressWarnings("UnstableApiUsage")
    @Override
    public @NotNull ItemStack defaultItemStack() {
        ItemStack defaultItemStack = block.defaultItemStack();
        ItemStack stack = super.defaultItemStack().withType(defaultItemStack.getType());
        stack.setData(DataComponentTypes.ITEM_NAME, block.getDisplayName());
        stack.setData(DataComponentTypes.ITEM_MODEL, Key.key("electronics", block.getName().toLowerCase(Locale.ROOT)));
        for (DataComponentType dataType : defaultItemStack.getDataTypes()) {
            if (!defaultItemStack.isDataOverridden(dataType)) continue;
            if (dataType instanceof DataComponentType.Valued<?> valuedDataType) {
                setValuedData(stack, valuedDataType, defaultItemStack.getData(valuedDataType));
            } else if (dataType instanceof DataComponentType.NonValued nonValued) {
                if (defaultItemStack.hasData(nonValued)) {
                    stack.setData(nonValued);
                } else {
                    stack.unsetData(nonValued);
                }
            }
        }
        return stack;
    }

    @SuppressWarnings({"unchecked", "UnstableApiUsage"})
    private <T> void setValuedData(@NotNull ItemStack stack, @NotNull DataComponentType.Valued<T> dataType, Object value) {
        stack.setData(dataType, (T) value);
    }
}
