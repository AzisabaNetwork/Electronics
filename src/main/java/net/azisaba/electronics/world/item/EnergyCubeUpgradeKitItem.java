package net.azisaba.electronics.world.item;

import net.azisaba.electronics.world.BlockInteractData;
import net.azisaba.electronics.world.InteractResult;
import net.azisaba.electronics.world.block.EnergyCubeBlock;
import net.azisaba.electronics.world.block.state.ElectronicsBlockData;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class EnergyCubeUpgradeKitItem extends MachineUpgradeItem {
    private final EnergyCubeBlock source;
    private final EnergyCubeBlock target;

    public EnergyCubeUpgradeKitItem(String name, EnergyCubeBlock source, EnergyCubeBlock target) {
        super(name);
        if (source == target || target.getMaxStoredEnergy() < source.getMaxStoredEnergy()) {
            throw new IllegalArgumentException("Target cube must preserve the source capacity");
        }
        this.source = source;
        this.target = target;
    }

    @Override
    public @NotNull InteractResult useOn(@NotNull BlockInteractData interaction, @NotNull ItemStack itemStack) {
        if (!(interaction.data() instanceof ElectronicsBlockData data) || data.getBlock() != source
                || itemStack.isEmpty()) return InteractResult.PASS;

        var location = interaction.location();
        var region = interaction.electronics().getRegionIfLoaded(location);
        if (region == null || region.getBlockData(location) != data || location.getBlock().getType() != Material.GLASS) {
            return InteractResult.PASS;
        }

        var upgraded = data.withOwnerBlock(target.getName());
        if (!target.getBlockDisplay().replaceCube(location, data.getBaseProperties(), upgraded.getBaseProperties())) {
            return InteractResult.PASS;
        }
        region.setBlockData(location, upgraded);
        if (interaction.player().getGameMode() != GameMode.CREATIVE) {
            itemStack.setAmount(itemStack.getAmount() - 1);
        }
        interaction.setCancelled(true);
        interaction.player().sendActionBar(Component.translatable("gui.electronics.energy_cube.upgraded", target.getDisplayName()));
        return InteractResult.SUCCESS;
    }
}
