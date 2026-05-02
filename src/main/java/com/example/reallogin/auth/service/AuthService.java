package com.example.reallogin.auth.service;

import java.util.Optional;

import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.example.reallogin.auth.exception.EmailAlreadyExistsException;
import com.example.reallogin.auth.exception.InvalidCredentialsException;
import com.example.reallogin.auth.service.dto.AuthResponseDTO;
import com.example.reallogin.auth.service.dto.LoginRequestDTO;
import com.example.reallogin.auth.service.dto.RegisterRequestDTO;
import com.example.reallogin.auth.service.mapper.AuthMapper;
import com.example.reallogin.auth.service.util.AuthRequestNormalizationUtil;
import com.example.reallogin.common.logging.LogMaskingUtil;
import com.example.reallogin.common.logging.LoggingConstants;
import com.example.reallogin.security.JwtService;
import com.example.reallogin.user.model.AppUser;
import com.example.reallogin.user.repository.AppUserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

	private final AppUserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final AuthMapper authMapper;

	public AuthResponseDTO register(RegisterRequestDTO request) {
		RegisterRequestDTO normalizedRequest = AuthRequestNormalizationUtil.normalizeRegisterValues(request);
		String maskedEmail = LogMaskingUtil.maskEmail(normalizedRequest.getEmail());

		log.info("Registration requested, Email [{}]", maskedEmail);

		if (userRepository.existsByEmail(normalizedRequest.getEmail())) {
			log.warn("Registration rejected, Email already exists, Email [{}]", maskedEmail);
			throw new EmailAlreadyExistsException(normalizedRequest.getEmail());
		}

		try {
			String encodedPassword = passwordEncoder.encode(normalizedRequest.getPassword());
			AppUser user = authMapper.toAppUser(normalizedRequest, encodedPassword);

			userRepository.save(user);

			MDC.put(LoggingConstants.USER_ID, String.valueOf(user.getId()));
			MDC.put(LoggingConstants.EMAIL, maskedEmail);

			log.info("User registered successfully, User ID [{}], Email [{}]", user.getId(), maskedEmail);

			String token = jwtService.generateToken(user);

			return authMapper.toAuthResponseDTO(token, jwtService.getExpirationMinutes());
		} catch (DataIntegrityViolationException ex) {
			log.warn("Registration failed due to data integrity issue, Email [{}], Reason [{}]", maskedEmail,
					ex.getMessage(), ex);
			throw new EmailAlreadyExistsException(normalizedRequest.getEmail());
		}
	}

	public AuthResponseDTO login(LoginRequestDTO request) {
		LoginRequestDTO normalizedRequest = AuthRequestNormalizationUtil.normalizeLoginValues(request);
		String maskedEmail = LogMaskingUtil.maskEmail(normalizedRequest.getEmail());

		log.info("Login requested, Email [{}]", maskedEmail);

		try {
			authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normalizedRequest.getEmail(),
					normalizedRequest.getPassword()));
		} catch (AuthenticationException ex) {
			log.warn("Login rejected due to authentication failure, Email [{}], Reason [{}]", maskedEmail,
					ex.getMessage(), ex);
			throw new InvalidCredentialsException();
		}

		Optional<AppUser> userCandidate = userRepository.findByEmail(normalizedRequest.getEmail());
		if (userCandidate.isEmpty()) {
			throw new InvalidCredentialsException();
		}

		AppUser user = userCandidate.get();

		MDC.put(LoggingConstants.USER_ID, String.valueOf(user.getId()));
		MDC.put(LoggingConstants.EMAIL, maskedEmail);

		log.info("Login successful, User ID [{}], Email [{}]", user.getId(), maskedEmail);

		String token = jwtService.generateToken(user);

		return authMapper.toAuthResponseDTO(token, jwtService.getExpirationMinutes());
	}
}
