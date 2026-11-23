package net.azisaba.electronics.world.block;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public record BlockProperties(boolean swingHandOnInteract) {
    public static final BlockProperties DEFAULT = builder().build();

    @Contract("-> new")
    public @NotNull Builder toBuilder() {
        return builder().swingHandOnInteract(swingHandOnInteract);
    }

    @Contract("-> new")
    public static @NotNull Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private boolean swingHandOnInteract = false;

        /**
         * Sets the flag to swing hand on interact. Even if the flag is set to false, the hand still can be swing via API.
         * @param flag whether to swing hand on interact on block
         * @return builder
         */
        @Contract("_ -> this")
        public Builder swingHandOnInteract(boolean flag) {
            this.swingHandOnInteract = flag;
            return this;
        }

        @Contract("-> new")
        public @NotNull BlockProperties build() {
            return new BlockProperties(swingHandOnInteract);
        }
    }
}
