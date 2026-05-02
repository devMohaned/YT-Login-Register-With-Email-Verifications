package com.example.reallogin.common.util;

import java.util.Locale;

public final class InputNormalizationUtil {

	private InputNormalizationUtil() {
	}

	public static String normalizeEmail(String email) {
		String normalized = normalizeText(email);
		return normalized == null ? null : normalized.toLowerCase(Locale.ROOT);
	}

	public static String normalizeText(String value) {
		if (value == null) {
			return null;
		}

		String trimmedValue = value.trim();
		return trimmedValue.isEmpty() ? null : trimmedValue;
	}
}
