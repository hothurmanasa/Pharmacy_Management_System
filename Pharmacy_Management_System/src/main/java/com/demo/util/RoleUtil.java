package com.demo.util;

public class RoleUtil {

	public static final String ADMIN_EMAIL = "admin@pharmacy.demo";

	public static final String ADMIN = "ADMIN";
	public static final String USER = "USER";

	public static final String ADMIN_DASHBOARD = "/medicines/dashboard";
	public static final String USER_DASHBOARD = "/medicines/user-dashboard";

	// exact match on the whole address (case-insensitive); lookalikes do not count
	public static boolean isAdminEmail(String email) {
		return email != null && ADMIN_EMAIL.equalsIgnoreCase(email.trim());
	}

	public static String roleFor(String email) {
		return isAdminEmail(email) ? ADMIN : USER;
	}

	public static String dashboardFor(String email) {
		return isAdminEmail(email) ? ADMIN_DASHBOARD : USER_DASHBOARD;
	}
}
