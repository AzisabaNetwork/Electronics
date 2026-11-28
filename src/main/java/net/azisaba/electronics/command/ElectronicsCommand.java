package net.azisaba.electronics.command;

import net.azisaba.electronics.Electronics;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public interface ElectronicsCommand {
    void execute(@NotNull Electronics electronics, @NotNull CommandSender sender, @NotNull String @NotNull [] args) throws Exception;

    @NotNull
    String getName();

    @NotNull
    String getDescription();

    @NotNull
    default List<String> getUsage() {
        return Collections.emptyList();
    }

    @NotNull
    default Stream<String> getSuggestions(@NotNull Electronics electronics, @NotNull CommandSender sender, @NotNull String @NotNull [] args) throws Exception {
        return getUsage().stream();
    }

    @NotNull
    default String getFullUsage() {
        return ("/electronics " + getName() + " " + getUsage()).trim();
    }

    default boolean hasPermission(@NotNull CommandSender sender) {
        return sender.hasPermission("electronics.command." + getName());
    }
}
