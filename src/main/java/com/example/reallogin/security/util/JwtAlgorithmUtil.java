package com.example.reallogin.security.util;

import java.util.Locale;

import com.example.reallogin.common.util.ErrorUtil;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

public final class JwtAlgorithmUtil {

	private JwtAlgorithmUtil() {
	}

	public static MacAlgorithm resolveMacAlgorithm(String configuredAlgorithm) {
		return switch (normalize(configuredAlgorithm)) {
		case "hmacsha256", "hs256" -> MacAlgorithm.HS256;
		case "hmacsha384", "hs384" -> MacAlgorithm.HS384;
		case "hmacsha512", "hs512" -> MacAlgorithm.HS512;
		default -> throw unsupportedAlgorithm(configuredAlgorithm);
		};
	}

	public static String resolveJcaAlgorithmName(String configuredAlgorithm) {
		return switch (normalize(configuredAlgorithm)) {
		case "hmacsha256", "hs256" -> "HmacSHA256";
		case "hmacsha384", "hs384" -> "HmacSHA384";
		case "hmacsha512", "hs512" -> "HmacSHA512";
		default -> throw unsupportedAlgorithm(configuredAlgorithm);
		};
	}

	private static String normalize(String configuredAlgorithm) {
		if (configuredAlgorithm == null || configuredAlgorithm.isBlank()) {
			throw new IllegalStateException(ErrorUtil.Message.JWT_ALGORITHM_MISSING);
		}
		return configuredAlgorithm.trim().toLowerCase(Locale.ROOT);
	}

	private static IllegalStateException unsupportedAlgorithm(String configuredAlgorithm) {
		return new IllegalStateException(ErrorUtil.Message.unsupportedJwtAlgorithm(configuredAlgorithm));
	}
}
