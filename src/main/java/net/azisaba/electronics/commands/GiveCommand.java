package net.azisaba.electronics.commands;

import net.azisaba.electronics.Electronics;
import net.azisaba.electronics.Registries;
import net.azisaba.electronics.command.ElectronicsCommand;
import net.azisaba.electronics.world.item.ElectronicsItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public class GiveCommand implements ElectronicsCommand {
    @Override
    public void execute(@NotNull Electronics electronics, @NotNull CommandSender sender, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            return;
        }
        ElectronicsItem item = Registries.ITEM.get(args[0]);
        if (item == null) {
            sender.sendMessage(Component.text("No such item: " + args[0], NamedTextColor.RED));
            return;
        }
        int amount = args.length == 1 ? 1 : Integer.parseInt(args[1]);
        player.getInventory().addItem(item.defaultItemStack().asQuantity(amount));
        player.sendMessage(Component.text("Gave " + amount + " " + item.getName() + " to " + player.getName(), NamedTextColor.GREEN));
    }

    @Override
    public @NotNull Stream<String> getSuggestions(@NotNull Electronics electronics, @NotNull CommandSender sender, @NotNull String @NotNull [] args) {
        if (args.length == 0) {
            return Registries.ITEM.keySet().stream();
        }
        return Registries.ITEM.keySet().stream().filter(s -> s.startsWith(args[0]));
    }

    @Override
    public @NotNull String getName() {
        return "give";
    }

    @Override
    public @NotNull String getDescription() {
        return "Give item to player";
    }
}
