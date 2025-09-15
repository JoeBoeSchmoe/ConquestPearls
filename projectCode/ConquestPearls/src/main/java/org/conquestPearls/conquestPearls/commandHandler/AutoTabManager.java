package org.conquestpearls.conquestPearls.commandHandler;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 🔄 AutoTabManager
 * Provides context-aware tab suggestions for all ConquestPearls commands.
 */
public class AutoTabManager {

    private static final List<String> ROOT_COMMANDS = List.of(
            "admin"
    );

    private static final List<String> ADMIN_SUBCOMMANDS = Arrays.asList(
            "help",
            "reload",
            "give"
    );

    // Common amount suggestions (fast picks)
    private static final List<String> AMOUNT_SUGGESTIONS = Arrays.asList("1", "8", "16", "32", "64");

    // Pearl types (future: pull from your registry; for now only vanilla)
    private static final List<String> PEARL_TYPES = Collections.singletonList("vanilla");

    public static List<String> getSuggestions(@NotNull CommandSender sender, @NotNull String[] args) {
        if (!(sender instanceof Player)) return Collections.emptyList();

        // /pearls <root>
        if (args.length == 1) {
            return partialMatch(args[0], ROOT_COMMANDS);
        }

        // /pearls admin <sub>
        if (args[0].equalsIgnoreCase("admin")) {
            if (args.length == 2) {
                return partialMatch(args[1], ADMIN_SUBCOMMANDS);
            }

            // /pearls admin give <player>
            if (args.length == 3 && args[1].equalsIgnoreCase("give")) {
                List<String> online = Bukkit.getOnlinePlayers()
                        .stream()
                        .map(Player::getName)
                        .toList();
                return partialMatch(args[2], online);
            }

            // /pearls admin give <player> <amount>
            if (args.length == 4 && args[1].equalsIgnoreCase("give")) {
                return partialMatch(args[3], AMOUNT_SUGGESTIONS);
            }

            // /pearls admin give <player> <amount> [type]
            if (args.length == 5 && args[1].equalsIgnoreCase("give")) {
                return partialMatch(args[4], PEARL_TYPES);
            }
        }

        return Collections.emptyList();
    }

    private static List<String> partialMatch(String input, List<String> options) {
        if (input == null || input.isEmpty()) return new ArrayList<>(options);
        List<String> matches = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase().startsWith(input.toLowerCase())) {
                matches.add(option);
            }
        }
        return matches;
    }
}
