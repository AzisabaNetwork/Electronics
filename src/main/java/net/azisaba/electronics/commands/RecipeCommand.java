package net.azisaba.electronics.commands;

import net.azisaba.electronics.Electronics;
import net.azisaba.electronics.command.ElectronicsCommand;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class RecipeCommand implements ElectronicsCommand {
    @Override
    public void execute(@NotNull Electronics electronics, @NotNull CommandSender sender,
                        @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.translatable("gui.electronics.recipe.player_only"));
            return;
        }
        if (args.length > 1 || (args.length == 1 && !args[0].equalsIgnoreCase("all"))) {
            sender.sendMessage(Component.text("Usage: /electronics recipe [all]"));
            return;
        }
        electronics.openRecipeMenu(player, args.length == 0);
    }

    @Override
    public @NotNull String getName() {
        return "recipe";
    }

    @Override
    public @NotNull String getDescription() {
        return "Browse crafting table and Redstone Infuser recipes";
    }

    @Override
    public @NotNull List<String> getUsage() {
        return List.of("[all]");
    }

    @Override
    public @NotNull Stream<String> getSuggestions(@NotNull Electronics electronics, @NotNull CommandSender sender,
                                                   @NotNull String @NotNull [] args) {
        return args.length <= 1 && (args.length == 0 || "all".startsWith(args[0].toLowerCase(Locale.ROOT)))
                ? Stream.of("all") : Stream.empty();
    }
}
