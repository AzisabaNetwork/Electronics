package net.azisaba.electronics.world.item;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.azisaba.electronics.Registries;
import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.block.ElectronicsBlock;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class WrenchItem extends ElectronicsItem {
    @Override
    public @NotNull String getName() {
        return "wrench";
    }

    @Override
    public @NotNull InteractResult useOn(@NotNull BlockInteractData data, @NotNull ItemStack itemStack) {
        if (!data.player().isSneaking()) {
            InteractResult result = data.data().getBlock().onWrench(data);
            if (result == InteractResult.SUCCESS) {
                data.setCancelled(true);
            }
            return result;
        }
        ElectronicsBlock block = data.data().getBlock();
        block.destroy(data.electronics(), data.player(), data.location(), data.data(), () -> data.setCancelled(true));
        if (data.isCancelled()) {
            return InteractResult.PASS;
        }
        if (Registries.ITEM.get(BlockItem.nameFor(block)) instanceof BlockItem blockItem) {
            ItemStack recovered = blockItem.defaultItemStack();
            block.writeRecoveryData(recovered, data.data());
            data.location().getWorld().dropItemNaturally(data.location().toCenterLocation(), recovered);
        }
        if (decrementDamage(itemStack, 1)) {
            data.player().playSound(data.player().getLocation(), Sound.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 1.0f, 1.0f);
        }
        data.setCancelled(true);
        return InteractResult.SUCCESS;
    }

    @SuppressWarnings("UnstableApiUsage")
    @Override
    public @NotNull ItemStack defaultItemStack() {
        ItemStack stack = super.defaultItemStack();
        stack.setData(DataComponentTypes.MAX_STACK_SIZE, 1);
        stack.setData(DataComponentTypes.MAX_DAMAGE, 128);
        stack.setData(DataComponentTypes.ITEM_MODEL, Key.key("electronics", "wrench"));
        stack.setData(DataComponentTypes.ITEM_NAME, Component.translatable("item.electronics.wrench"));
        return stack;
    }
}
