package org.conquestpearls.conquestPearls.commandHandler.subcommandHandler;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.conquestpearls.conquestPearls.ConquestPearls;
import org.conquestpearls.conquestPearls.commandHandler.permissionHandler.PermissionManager;
import org.conquestpearls.conquestPearls.commandHandler.permissionHandler.PermissionModels;
import org.conquestpearls.conquestPearls.responseHandler.MessageResponseManager;
import org.conquestpearls.conquestPearls.responseHandler.messageModels.AdminMessageModels;

import java.util.HashMap;
import java.util.Map;

/**
 * 🛠 AdminCommands
 * Handles all /pearls admin subcommands.
 */
public class AdminCommands {

    /**
     * Routes /pearls admin <sub> commands
     */
    public static boolean handle(Player player, String[] args) {
        // Guard against too few args ("/pearls admin")
        if (args.length < 2) {
            MessageResponseManager.send(player, AdminMessageModels.ADMIN_USAGE_HINT);
            return true;
        }

        String sub = args[1].toLowerCase();

        return switch (sub) {
            case "reload" -> handleReload(player);
            case "help" -> {
                MessageResponseManager.sendHelpPage(player, "admin-help", 1);
                yield true;
            }
            case "give" -> handleGive(player, args);
            default -> {
                MessageResponseManager.send(player, AdminMessageModels.ADMIN_USAGE_HINT);
                yield true;
            }
        };
    }

    private static boolean handleReload(Player player) {
        if (!PermissionManager.has(player, PermissionModels.ADMIN_RELOAD)) {
            MessageResponseManager.send(player, AdminMessageModels.NO_PERMISSION);
            return true;
        }

        ConquestPearls.getInstance().reload();
        MessageResponseManager.send(player, AdminMessageModels.CONFIG_RELOADED);
        return true;
    }

    /**
     * /pearls admin give <player> <amount> [type]
     * - type is optional; defaults to "vanilla"
     */
    private static boolean handleGive(Player sender, String[] args) {
        if (!PermissionManager.has(sender, PermissionModels.ADMIN_GIVE)) {
            MessageResponseManager.send(sender, AdminMessageModels.NO_PERMISSION);
            return true;
        }

        // Validate arguments
        if (args.length < 4) {
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_USAGE);
            return true;
        }

        String targetName = args[2];
        String amountStr  = args[3];
        String type       = (args.length >= 5) ? args[4].toLowerCase() : "vanilla";

        // Resolve target
        Player target = Bukkit.getPlayerExact(targetName);
        if (target == null) {
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_FAILED_OFFLINE,
                    placeholders("player", targetName));
            return true;
        }

        // Validate amount
        int amount;
        try {
            amount = Integer.parseInt(amountStr);
        } catch (NumberFormatException ex) {
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_FAILED_AMOUNT,
                    placeholders("amount", amountStr));
            return true;
        }
        if (amount <= 0) {
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_FAILED_AMOUNT,
                    placeholders("amount", amountStr));
            return true;
        }

        // Type routing: only "vanilla" supported for now
        if (!type.equals("vanilla")) {
            // Later: custom pearl factory lookup (by registry/type id)
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_FAILED_TYPE,
                    placeholders("type", type));
            return true;
        }

        // Build the vanilla pearl item
        ItemStack pearls = new ItemStack(Material.ENDER_PEARL, amount);

        // Capacity pre-check (avoid partial delivery)
        if (!hasCapacityFor(target.getInventory(), pearls)) {
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_FAILED_INVENTORY,
                    placeholders("player", target.getName()));
            return true;
        }

        // Perform the give
        Map<Integer, ItemStack> leftovers = target.getInventory().addItem(pearls);
        if (!leftovers.isEmpty()) {
            // Shouldn't happen thanks to capacity check, but handle defensively
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_FAILED_INVENTORY,
                    placeholders("player", target.getName()));
            return true;
        }

        // Feedback (sender + receiver)
        Map<String, String> base = placeholders(
                "player", target.getName(),
                "sender", sender.getName(),
                "amount", String.valueOf(amount),
                "type", "vanilla"
        );

        if (sender.getUniqueId().equals(target.getUniqueId())) {
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_SUCCESS_SELF, base);
        } else {
            MessageResponseManager.send(sender, AdminMessageModels.GIVE_SUCCESS_SENDER, base);
            MessageResponseManager.send(target, AdminMessageModels.GIVE_SUCCESS_RECEIVER, base);
        }

        return true;
    }

    /**
     * Calculates if the inventory can fully accept the given stack amount (no partials).
     * Considers merging with existing stacks and empty slots.
     */
    private static boolean hasCapacityFor(Inventory inv, ItemStack stack) {
        int toInsert = stack.getAmount();
        int maxStack = stack.getMaxStackSize();

        // Merge into existing stacks of the same type/meta first
        for (ItemStack content : inv.getContents()) {
            if (content == null || content.getType() != stack.getType()) continue;
            if (!content.isSimilar(new ItemStack(stack.getType()))) continue; // strict similarity if you add meta later

            int space = maxStack - content.getAmount();
            if (space <= 0) continue;

            int used = Math.min(space, toInsert);
            toInsert -= used;
            if (toInsert <= 0) return true;
        }

        // Then count empty slots, each can hold up to maxStack
        int emptySlots = 0;
        for (ItemStack content : inv.getContents()) {
            if (content == null || content.getType() == Material.AIR) emptySlots++;
        }

        int emptyCapacity = emptySlots * maxStack;
        return emptyCapacity >= toInsert;
    }

    // Small helper for placeholder maps
    private static Map<String, String> placeholders(String k1, String v1) {
        Map<String, String> map = new HashMap<>();
        map.put(k1, v1);
        return map;
    }

    private static Map<String, String> placeholders(String k1, String v1, String k2, String v2,
                                                    String k3, String v3, String k4, String v4) {
        Map<String, String> map = new HashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        map.put(k3, v3);
        map.put(k4, v4);
        return map;
    }
}
