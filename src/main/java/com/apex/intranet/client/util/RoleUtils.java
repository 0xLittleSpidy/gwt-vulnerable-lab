package com.apex.intranet.client.util;

/**
 * Formats internal role constants for UI display.
 */
public final class RoleUtils {
    private RoleUtils() {
    }

    public static String formatRole(String role) {
        if (role == null) {
            return "";
        }
        if ("ROLE_ADMIN".equalsIgnoreCase(role)) {
            return "Admin";
        }
        if ("ROLE_MANAGER".equalsIgnoreCase(role)) {
            return "Manager";
        }
        if ("ROLE_EMPLOYEE".equalsIgnoreCase(role)) {
            return "Employee";
        }
        return role;
    }
}
