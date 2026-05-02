package com.example.reallogin.security.util;

import java.util.Objects;

import com.example.reallogin.common.util.ErrorUtil;
import com.example.reallogin.user.model.AppUser;

public final class JwtValidationUtil {

	private JwtValidationUtil() {
	}

	public static void validateTokenInput(AppUser user, String issuer, long expirationMinutes, String algorithm) {
		Objects.requireNonNull(user, ErrorUtil.Message.JWT_USER_REQUIRED);

		if (user.getId() == null) {
			throw new IllegalArgumentException(ErrorUtil.Message.JWT_USER_ID_REQUIRED);
		}
		if (user.getEmail() == null || user.getEmail().isBlank()) {
			throw new IllegalArgumentException(ErrorUtil.Message.JWT_USER_EMAIL_REQUIRED);
		}
		if (issuer == null || issuer.isBlank()) {
			throw new IllegalStateException(ErrorUtil.Message.JWT_ISSUER_MISSING);
		}
		if (expirationMinutes <= 0) {
			throw new IllegalStateException(ErrorUtil.Message.JWT_EXPIRATION_INVALID);
		}

		JwtAlgorithmUtil.resolveMacAlgorithm(algorithm);
	}
}
