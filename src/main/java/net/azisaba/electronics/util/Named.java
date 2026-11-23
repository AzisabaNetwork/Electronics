package net.azisaba.electronics.util;

import org.jetbrains.annotations.NotNull;

public interface Named {
    @NotNull String getName();

    default @NotNull String getCapitalizedName() {
        String name = getName();
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }
}
