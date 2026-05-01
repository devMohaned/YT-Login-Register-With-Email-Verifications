package com.example.reallogin.common.logging;

public final class LogMaskingUtil {

	private LogMaskingUtil() {
	}

	public static String maskEmail(String email) {
		if (email == null || email.isBlank() || !email.contains("@")) {
			return "unknown";
		}

		String[] parts = email.split("@", 2);
		String name = parts[0];
		String domain = parts[1];

		if (name.length() <= 2) {
			return "**@" + domain;
		}

		return name.charAt(0) + "***" + name.charAt(name.length() - 1) + "@" + domain;
	}
}
