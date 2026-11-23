package net.azisaba.electronics.world.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.azisaba.electronics.world.block.ElectronicsBlock;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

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

    @Override
    public @NotNull ItemStack defaultItemStack() {
        ItemStack stack = super.defaultItemStack().withType(block.getItemMaterial());
        stack.setData(DataComponentTypes.ITEM_NAME, block.getDisplayName());
        return stack;
    }
}
