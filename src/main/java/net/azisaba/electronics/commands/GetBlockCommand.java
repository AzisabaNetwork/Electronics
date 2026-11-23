package net.azisaba.electronics.commands;

import net.azisaba.electronics.Electronics;
import net.azisaba.electronics.command.ElectronicsCommand;
import net.azisaba.electronics.world.RegionFile;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public class GetBlockCommand implements ElectronicsCommand {
    @Override
    public void execute(@NotNull Electronics electronics, @NotNull CommandSender sender, @NotNull String @NotNull [] args) throws Exception {
        if (!(sender instanceof Player player)) {
            return;
        }
        int x = Integer.parseInt(args[0]);
        int y = Integer.parseInt(args[1]);
        int z = Integer.parseInt(args[2]);
        Location location = new Location(player.getWorld(), x, y, z);
        RegionFile region = electronics.getRegionIfLoaded(location);
        if (region == null) {
            sender.sendMessage(Component.text("Region is not loaded"));
            return;
        }
        sender.sendMessage(Component.text(String.valueOf(region.getBlockData(location))));
    }

    @Override
    public @NotNull Stream<String> getSuggestions(@NotNull Electronics electronics, @NotNull CommandSender sender, @NotNull String @NotNull [] args) throws Exception {
        if (!(sender instanceof Player player)) {
            return Stream.empty();
        }
        if (args.length == 0) {
            RayTraceResult result = player.rayTraceBlocks(10);
            if (result == null) return Stream.empty();
            Block block = result.getHitBlock();
            if (block == null) return Stream.empty();
            return Stream.of(block.getX() + " " + block.getY() + " " + block.getZ());
        }
        return Stream.empty();
    }

    @Override
    public @NotNull String getName() {
        return "getBlock";
    }

    @Override
    public @NotNull String getDescription() {
        return "Get block information at specified position";
    }
}
