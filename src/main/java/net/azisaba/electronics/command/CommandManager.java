package net.azisaba.electronics.command;

import net.azisaba.electronics.ElectronicsPlugin;
import net.azisaba.electronics.commands.GetBlockCommand;
import net.azisaba.electronics.commands.GiveCommand;
import net.azisaba.electronics.commands.RecipeCommand;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

public class CommandManager implements TabExecutor {
    public static final List<ElectronicsCommand> COMMANDS = List.of(
            new GiveCommand(),
            new GetBlockCommand(),
            new RecipeCommand()
    );
    private final ElectronicsPlugin plugin;

    public CommandManager(ElectronicsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        try {
            ElectronicsCommand cmd = getCommand(sender, args[0]);
            if (cmd == null) {
                sender.sendMessage(Component.text("Unknown command: " + args[0], NamedTextColor.RED));
                return true;
            }
            String[] commandArguments = dropFirst(args);
            cmd.execute(plugin, sender, commandArguments);
        } catch (Exception e) {
            sender.sendMessage(Component.text("An error occurred while executing the command", NamedTextColor.RED).hoverEvent(HoverEvent.showText(stacktraceComponent(e))));
            plugin.getSLF4JLogger().error("An error occurred while executing the command", e);
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        try {
            if (args.length == 0) return COMMANDS.stream().filter(c -> c.hasPermission(sender)).map(ElectronicsCommand::getName).toList();
            ElectronicsCommand cmd = getCommand(sender, args[0]);
            if (cmd == null) {
                return COMMANDS.stream().filter(c -> c.hasPermission(sender)).map(ElectronicsCommand::getName).filter(s -> s.startsWith(args[0])).toList();
            }
            String[] commandArguments = dropFirst(args);
            return cmd.getSuggestions(plugin, sender, commandArguments).toList();
        } catch (Exception e) {
            plugin.getSLF4JLogger().error("An error occurred while tab completing the command", e);
            return List.of();
        }
    }

    public static @Nullable ElectronicsCommand getCommand(@NotNull CommandSender sender, String name) {
        for (ElectronicsCommand command : COMMANDS) {
            if (command.getName().equalsIgnoreCase(name) && command.hasPermission(sender)) return command;
        }
        return null;
    }

    public static String[] dropFirst(String[] array) {
        return Arrays.copyOfRange(array, 1, array.length);
    }

    public static @NotNull Component stacktraceComponent(Throwable t) {
        Component component = Component.text(t.getClass().getTypeName() + ": " + t.getMessage() + "\n");
        int collapsedInternals = 0;
        for (StackTraceElement element : t.getStackTrace()) {
            if (element.getClassName().startsWith("net.minecraft.") || element.getClassName().startsWith("org.lwjgl.") || element.getClassName().startsWith("com.mojang.")) {
                collapsedInternals++;
                continue;
            }
            if (collapsedInternals > 0) {
                component = component.append(Component.text("  <" + collapsedInternals + " Minecraft classes hidden>\n"));
                collapsedInternals = 0;
            }
            component = component.append(Component.text("  at " + element)).append(Component.newline());
        }
        if (collapsedInternals > 0) {
            component = component.append(Component.text("  <" + collapsedInternals + " Minecraft classes hidden>\n"));
        }
        if (t.getCause() != null) {
            component = component.append(Component.text("Caused by: ")).append(stacktraceComponent(t.getCause()));
        }
        return component;
    }
}
