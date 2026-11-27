package net.azisaba.electronics.world.block;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public record BlockProperties(boolean swingHandOnInteract, boolean blastResistant) {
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
        private boolean blastResistant = false;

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

        /**
         * Sets the flag to make the block blast resistant.
         * @param flag whether to make the block blast resistant
         * @return builder
         */
        @Contract("_ -> this")
        public Builder blastResistant(boolean flag) {
            this.blastResistant = flag;
            return this;
        }

        @Contract("-> new")
        public @NotNull BlockProperties build() {
            return new BlockProperties(swingHandOnInteract, blastResistant);
        }
    }
}
