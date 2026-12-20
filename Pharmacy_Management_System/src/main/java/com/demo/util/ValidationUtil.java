package com.demo.util;

import java.util.regex.Pattern;

/** Input-format checks shared by login and registration. */
public class ValidationUtil {

	
	private static final Pattern EMAIL = Pattern.compile(
			"^[A-Za-z0-9]+([._%+-][A-Za-z0-9]+)*@([A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");

	// letters, spaces, dot, apostrophe, hyphen; 3 to 60 characters, starts with a letter
	private static final Pattern FULL_NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{2,59}$");

	public static boolean isValidEmail(String email) {
		return email != null && email.length() <= 100 && EMAIL.matcher(email.trim()).matches();
	}

	public static boolean isValidFullName(String name) {
		return name != null && FULL_NAME.matcher(name.trim()).matches();
	}

	// emails are stored and compared in lower case
	public static String normalizeEmail(String email) {
		return email == null ? null : email.trim().toLowerCase();
	}
}
