package com.example.reallogin.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AuthTokenService {

	private static final int TOKEN_SIZE_BYTES = 32;
	private static final String HASH_ALGORITHM = "SHA-256";

	private final SecureRandom secureRandom = new SecureRandom();

	public String generateToken() {
		byte[] tokenBytes = new byte[TOKEN_SIZE_BYTES];
		secureRandom.nextBytes(tokenBytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
	}

	public String hashToken(String token) {
		try {
			MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
			byte[] hashedBytes = digest.digest(token.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hashedBytes);
		} catch (NoSuchAlgorithmException ex) {
			log.error("Token hash failed because configured algorithm is unavailable, Algorithm [{}]", HASH_ALGORITHM,
					ex);
			throw new IllegalStateException("Token hash algorithm is not supported", ex);
		}
	}
}
