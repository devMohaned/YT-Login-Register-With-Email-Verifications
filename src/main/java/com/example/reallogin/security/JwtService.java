package com.example.reallogin.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.example.reallogin.security.util.JwtAlgorithmUtil;
import com.example.reallogin.security.util.JwtValidationUtil;
import com.example.reallogin.user.model.AppUser;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

	private final JwtEncoder jwtEncoder;

	@Value("${app.jwt.issuer}")
	private String issuer;

	@Getter
	@Value("${app.jwt.expiration-minutes}")
	private long expirationMinutes;

	@Value("${app.jwt.algorithm}")
	private String jwtAlgorithm;

	public String generateToken(AppUser user) {
		JwtValidationUtil.validateTokenInput(user, issuer, expirationMinutes, jwtAlgorithm);
		Instant now = Instant.now();

		List<String> roles = user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();

		JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer).issuedAt(now)
				.expiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES)).subject(String.valueOf(user.getId()))
				.claim("email", user.getEmail()).claim("roles", roles).build();

		JwsHeader header = JwsHeader.with(JwtAlgorithmUtil.resolveMacAlgorithm(jwtAlgorithm)).build();

		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

		log.debug("JWT generated, User ID [{}], Expires In Minutes [{}], Roles [{}]", user.getId(), expirationMinutes,
				roles);

		return token;
	}

}
