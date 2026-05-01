package com.example.reallogin.auth.service;

import org.slf4j.MDC;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.reallogin.auth.exception.EmailAlreadyExistsException;
import com.example.reallogin.auth.exception.InvalidCredentialsException;
import com.example.reallogin.auth.service.dto.AuthResponseDTO;
import com.example.reallogin.auth.service.dto.LoginRequestDTO;
import com.example.reallogin.auth.service.dto.RegisterRequestDTO;
import com.example.reallogin.auth.service.mapper.AuthMapper;
import com.example.reallogin.common.logging.LogMaskingUtil;
import com.example.reallogin.common.logging.LoggingConstants;
import com.example.reallogin.security.JwtService;
import com.example.reallogin.user.model.AppUser;
import com.example.reallogin.user.repository.AppUserRepository;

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
		String maskedEmail = LogMaskingUtil.maskEmail(request.getEmail());

		log.info("Registration requested, Email [{}]", maskedEmail);

		if (userRepository.existsByEmail(request.getEmail())) {
			log.warn("Registration rejected, Email already exists, Email [{}]", maskedEmail);
			throw new EmailAlreadyExistsException(request.getEmail());
		}

		String encodedPassword = passwordEncoder.encode(request.getPassword());
		AppUser user = authMapper.toAppUser(request, encodedPassword);

		userRepository.save(user);

		MDC.put(LoggingConstants.USER_ID, String.valueOf(user.getId()));
		MDC.put(LoggingConstants.EMAIL, maskedEmail);

		log.info("User registered successfully, User ID [{}], Email [{}]", user.getId(), maskedEmail);

		String token = jwtService.generateToken(user);

		return authMapper.toAuthResponseDTO(token, jwtService.getExpirationMinutes());
	}

	public AuthResponseDTO login(LoginRequestDTO request) {
		String maskedEmail = LogMaskingUtil.maskEmail(request.getEmail());

		log.info("Login requested, Email [{}]", maskedEmail);

		authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

		AppUser user = userRepository.findByEmail(request.getEmail()).orElseThrow(InvalidCredentialsException::new);

		MDC.put(LoggingConstants.USER_ID, String.valueOf(user.getId()));
		MDC.put(LoggingConstants.EMAIL, maskedEmail);

		log.info("Login successful, User ID [{}], Email [{}]", user.getId(), maskedEmail);

		String token = jwtService.generateToken(user);

		return authMapper.toAuthResponseDTO(token, jwtService.getExpirationMinutes());
	}
}
