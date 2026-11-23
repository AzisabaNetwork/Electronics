package net.azisaba.electronics.util;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.CustomModelData;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ItemStackUtils {
    public static @NotNull Builder builder(@NotNull Material type) {
        return new Builder(type);
    }

    @SuppressWarnings("UnstableApiUsage")
    public static class Builder {
        private final Material type;
        private CustomModelData customModelData = null;

        public Builder(@NotNull Material type) {
            this.type = type;
        }

        public @NotNull Builder customModelData(@NotNull CustomModelData customModelData) {
            this.customModelData = customModelData;
            return this;
        }

        public @NotNull ItemStack build() {
            ItemStack item = new ItemStack(type);
            if (customModelData != null) item.setData(DataComponentTypes.CUSTOM_MODEL_DATA, customModelData);
            return item;
        }
    }
}
