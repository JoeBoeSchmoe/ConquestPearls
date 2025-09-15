package org.conquestpearls.conquestPearls.commandHandler.subcommandHandler;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.conquestpearls.conquestPearls.commandHandler.permissionHandler.PermissionManager;
import org.conquestpearls.conquestPearls.commandHandler.permissionHandler.PermissionModels;
import org.conquestpearls.conquestPearls.responseHandler.MessageResponseManager;
import org.conquestpearls.conquestPearls.responseHandler.messageModels.AdminMessageModels;
import org.conquestpearls.conquestPearls.responseHandler.messageModels.UserMessageModels;

/**
 * 🎮 UserCommands
 * Handles all non-admin /pearls subcommands.
 * Currently redirects to admin usage hints only — non-admin commands not available yet.
 */
public class UserCommands {

    public static boolean handle(Player player, String subcommand, String[] args) {
        // Non-admin access is not supported yet
        MessageResponseManager.send(player, AdminMessageModels.ADMIN_USAGE_HINT);
        return true;
    }

    /**
     * Sends a message to console or command blocks that this command is player-only.
     */
    public static boolean sendNotPlayer(CommandSender sender) {
        MessageResponseManager.send((Player) sender, UserMessageModels.NOT_PLAYER);
        return true;
    }

    /**
     * Sends the general usage hint (admin help) to players without arguments.
     */
    public static boolean sendUsageHint(Player player) {
        if (!PermissionManager.has(player, PermissionModels.ADMIN_BASE)) {
            MessageResponseManager.send(player, AdminMessageModels.NO_PERMISSION);
            return true;
        }

        MessageResponseManager.send(player, AdminMessageModels.ADMIN_USAGE_HINT);
        return true;
    }
}
