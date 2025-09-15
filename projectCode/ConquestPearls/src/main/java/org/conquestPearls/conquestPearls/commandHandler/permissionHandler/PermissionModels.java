package org.conquestpearls.conquestPearls.commandHandler.permissionHandler;

/**
 * 🔐 PermissionModels
 * Enum of all permission nodes used in ConquestPearls.
 */
public enum PermissionModels {

    // 🎮 User Permissions
    USER_BASE("conquestpearls.user.basecommand"),
    USER_HELP("conquestpearls.user.help"),
    USER_ALL("conquestpearls.user.*"),

    // 🛠 Admin Permissions
    ADMIN_BASE("conquestpearls.admin"),
    ADMIN_RELOAD("conquestpearls.admin.reload"),
    ADMIN_GIVE("conquestpearls.admin.give"),
    ADMIN_ALL("conquestpearls.admin.*");

    private final String node;

    PermissionModels(String node) {
        this.node = node;
    }

    public String getNode() {
        return node;
    }

    @Override
    public String toString() {
        return node;
    }
}
