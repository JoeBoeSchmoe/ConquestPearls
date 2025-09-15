package org.conquestpearls.conquestPearls.responseHandler.messageModels;

/**
 * 🛠️ AdminMessageModels
 * Enum keys for referencing structured adminMessages.yml paths.
 */
public enum AdminMessageModels {

    // 🚫 Permissions & errors
    NO_PERMISSION("no-permission"),
    UNKNOWN_ADMIN_COMMAND("unknown-admin-command"),

    // 🔄 Config actions
    CONFIG_RELOADED("config-reloaded"),

    // 🛠️ Admin help
    ADMIN_HELP("admin-help"),
    ADMIN_USAGE_HINT("admin-usage-hint"),

    // 🎁 Give command
    GIVE_USAGE("give-usage"),
    GIVE_SUCCESS_SELF("give-success-self"),
    GIVE_SUCCESS_SENDER("give-success-sender"),
    GIVE_SUCCESS_RECEIVER("give-success-receiver"),

    GIVE_FAILED_OFFLINE("give-failed-offline"),
    GIVE_FAILED_AMOUNT("give-failed-amount"),
    GIVE_FAILED_INVENTORY("give-failed-inventory"),
    GIVE_FAILED_TYPE("give-failed-type");

    private final String path;

    AdminMessageModels(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
