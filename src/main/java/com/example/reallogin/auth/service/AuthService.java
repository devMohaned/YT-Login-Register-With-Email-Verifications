package com.example.reallogin.auth.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.reallogin.auth.exception.EmailAlreadyExistsException;
import com.example.reallogin.auth.exception.EmailNotVerifiedException;
import com.example.reallogin.auth.exception.InvalidCredentialsException;
import com.example.reallogin.auth.exception.InvalidOrExpiredTokenException;
import com.example.reallogin.auth.service.dto.ActionResponseDTO;
import com.example.reallogin.auth.service.dto.AuthResponseDTO;
import com.example.reallogin.auth.service.dto.ForgotPasswordRequestDTO;
import com.example.reallogin.auth.service.dto.LoginRequestDTO;
import com.example.reallogin.auth.service.dto.RegisterRequestDTO;
import com.example.reallogin.auth.service.dto.ResendVerificationRequestDTO;
import com.example.reallogin.auth.service.dto.ResetPasswordRequestDTO;
import com.example.reallogin.auth.service.dto.VerifyEmailRequestDTO;
import com.example.reallogin.auth.service.mapper.AuthMapper;
import com.example.reallogin.auth.service.util.AuthRequestNormalizationUtil;
import com.example.reallogin.common.logging.LogMaskingUtil;
import com.example.reallogin.common.logging.LoggingConstants;
import com.example.reallogin.common.util.ErrorUtil;
import com.example.reallogin.common.util.InputNormalizationUtil;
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
	private final AuthTokenService authTokenService;
	private final AuthEmailService authEmailService;

	@Value("${app.auth.email-verification-token-expiration-minutes}")
	private long emailVerificationTokenExpirationMinutes;

	@Value("${app.auth.password-reset-token-expiration-minutes}")
	private long passwordResetTokenExpirationMinutes;

	@Transactional
	public ActionResponseDTO register(RegisterRequestDTO request) {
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
			user.setEmailVerified(false);
			String verificationToken = issueEmailVerificationToken(user);

			userRepository.save(user);

			MDC.put(LoggingConstants.USER_ID, String.valueOf(user.getId()));
			MDC.put(LoggingConstants.EMAIL, maskedEmail);
			authEmailService.sendVerificationEmail(user, verificationToken);

			log.info("User registered successfully. Verification email sent, User ID [{}], Email [{}]", user.getId(),
					maskedEmail);

			return ActionResponseDTO.builder().message(ErrorUtil.Message.VERIFICATION_EMAIL_SENT).build();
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
		} catch (DisabledException ex) {
			log.warn("Login rejected due to unverified email, Email [{}], Reason [{}]", maskedEmail, ex.getMessage(),
					ex);
			throw new EmailNotVerifiedException();
		} catch (AuthenticationException ex) {
			log.warn("Login rejected due to authentication failure, Email [{}], Reason [{}]", maskedEmail,
					ex.getMessage(), ex);
			throw new InvalidCredentialsException();
		}

		Optional<AppUser> userCandidate = userRepository.findByEmail(normalizedRequest.getEmail());
		if (userCandidate.isEmpty()) {
			log.warn("Login rejected because authenticated user record was not found, Email [{}]", maskedEmail);
			throw new InvalidCredentialsException();
		}

		AppUser user = userCandidate.get();

		MDC.put(LoggingConstants.USER_ID, String.valueOf(user.getId()));
		MDC.put(LoggingConstants.EMAIL, maskedEmail);

		log.info("Login successful, User ID [{}], Email [{}]", user.getId(), maskedEmail);

		String token = jwtService.generateToken(user);

		return authMapper.toAuthResponseDTO(token, jwtService.getExpirationMinutes());
	}

	@Transactional
	public ActionResponseDTO verifyEmail(VerifyEmailRequestDTO request) {
		return verifyEmailToken(request.getToken());
	}

	@Transactional
	public ActionResponseDTO verifyEmailToken(String token) {
		String tokenHash = normalizeAndHashToken(token,
				ErrorUtil.Message.INVALID_OR_EXPIRED_VERIFICATION_TOKEN);

		Optional<AppUser> userCandidate = userRepository.findByEmailVerificationTokenHash(tokenHash);
		if (userCandidate.isEmpty()) {
			log.warn("Email verification rejected, Reason [Token not found]");
			throw new InvalidOrExpiredTokenException(ErrorUtil.Message.INVALID_OR_EXPIRED_VERIFICATION_TOKEN);
		}

		AppUser user = userCandidate.get();
		if (isTokenExpired(user.getEmailVerificationTokenExpiresAt())) {
			String maskedEmail = LogMaskingUtil.maskEmail(user.getEmail());
			log.warn("Email verification rejected, Reason [Token expired], User ID [{}], Email [{}]", user.getId(),
					maskedEmail);
			throw new InvalidOrExpiredTokenException(ErrorUtil.Message.INVALID_OR_EXPIRED_VERIFICATION_TOKEN);
		}

		user.setEmailVerified(true);
		user.setEmailVerificationTokenHash(null);
		user.setEmailVerificationTokenExpiresAt(null);
		userRepository.save(user);

		String maskedEmail = LogMaskingUtil.maskEmail(user.getEmail());
		log.info("Email verified successfully, User ID [{}], Email [{}]", user.getId(), maskedEmail);

		return ActionResponseDTO.builder().message(ErrorUtil.Message.EMAIL_VERIFIED_SUCCESSFULLY).build();
	}

	@Transactional
	public ActionResponseDTO resendVerificationEmail(ResendVerificationRequestDTO request) {
		String normalizedEmail = AuthRequestNormalizationUtil.normalizeEmail(request.getEmail());
		String maskedEmail = LogMaskingUtil.maskEmail(normalizedEmail);

		log.info("Resend verification requested, Email [{}]", maskedEmail);

		Optional<AppUser> userCandidate = userRepository.findByEmail(normalizedEmail);
		if (userCandidate.isEmpty()) {
			log.info("Resend verification completed with no matching user, Email [{}]", maskedEmail);
			return ActionResponseDTO.builder().message(ErrorUtil.Message.VERIFICATION_EMAIL_SENT).build();
		}

		AppUser user = userCandidate.get();
		if (user.isEmailVerified()) {
			log.info("Resend verification skipped because email is already verified, User ID [{}], Email [{}]",
					user.getId(), maskedEmail);
			return ActionResponseDTO.builder().message(ErrorUtil.Message.EMAIL_ALREADY_VERIFIED).build();
		}

		String verificationToken = issueEmailVerificationToken(user);
		userRepository.save(user);
		authEmailService.sendVerificationEmail(user, verificationToken);

		log.info("Verification email resent successfully, User ID [{}], Email [{}]", user.getId(), maskedEmail);

		return ActionResponseDTO.builder().message(ErrorUtil.Message.VERIFICATION_EMAIL_SENT).build();
	}

	@Transactional
	public ActionResponseDTO forgotPassword(ForgotPasswordRequestDTO request) {
		String normalizedEmail = AuthRequestNormalizationUtil.normalizeEmail(request.getEmail());
		String maskedEmail = LogMaskingUtil.maskEmail(normalizedEmail);

		log.info("Forgot password requested, Email [{}]", maskedEmail);

		Optional<AppUser> userCandidate = userRepository.findByEmail(normalizedEmail);
		if (userCandidate.isEmpty()) {
			log.info("Forgot password completed with no matching user, Email [{}]", maskedEmail);
			return ActionResponseDTO.builder().message(ErrorUtil.Message.FORGOT_PASSWORD_EMAIL_SENT).build();
		}

		AppUser user = userCandidate.get();
		if (!user.isEmailVerified()) {
			log.info("Forgot password ignored for unverified email, User ID [{}], Email [{}]", user.getId(),
					maskedEmail);
			return ActionResponseDTO.builder().message(ErrorUtil.Message.FORGOT_PASSWORD_EMAIL_SENT).build();
		}

		String resetToken = issuePasswordResetToken(user);
		userRepository.save(user);
		authEmailService.sendPasswordResetEmail(user, resetToken);

		log.info("Forgot password email sent successfully, User ID [{}], Email [{}]", user.getId(), maskedEmail);

		return ActionResponseDTO.builder().message(ErrorUtil.Message.FORGOT_PASSWORD_EMAIL_SENT).build();
	}

	@Transactional
	public ActionResponseDTO resetPassword(ResetPasswordRequestDTO request) {
		String tokenHash = normalizeAndHashToken(request.getToken(), ErrorUtil.Message.INVALID_OR_EXPIRED_RESET_TOKEN);

		Optional<AppUser> userCandidate = userRepository.findByPasswordResetTokenHash(tokenHash);
		if (userCandidate.isEmpty()) {
			log.warn("Password reset rejected, Reason [Token not found]");
			throw new InvalidOrExpiredTokenException(ErrorUtil.Message.INVALID_OR_EXPIRED_RESET_TOKEN);
		}

		AppUser user = userCandidate.get();
		if (isTokenExpired(user.getPasswordResetTokenExpiresAt())) {
			String maskedEmail = LogMaskingUtil.maskEmail(user.getEmail());
			log.warn("Password reset rejected, Reason [Token expired], User ID [{}], Email [{}]", user.getId(),
					maskedEmail);
			throw new InvalidOrExpiredTokenException(ErrorUtil.Message.INVALID_OR_EXPIRED_RESET_TOKEN);
		}

		user.setPassword(passwordEncoder.encode(request.getNewPassword()));
		user.setPasswordResetTokenHash(null);
		user.setPasswordResetTokenExpiresAt(null);
		userRepository.save(user);

		String maskedEmail = LogMaskingUtil.maskEmail(user.getEmail());
		log.info("Password reset completed successfully, User ID [{}], Email [{}]", user.getId(), maskedEmail);

		return ActionResponseDTO.builder().message(ErrorUtil.Message.PASSWORD_RESET_SUCCESS).build();
	}

	private String issueEmailVerificationToken(AppUser user) {
		String rawToken = authTokenService.generateToken();
		user.setEmailVerificationTokenHash(authTokenService.hashToken(rawToken));
		user.setEmailVerificationTokenExpiresAt(tokenExpiresAt(emailVerificationTokenExpirationMinutes));
		return rawToken;
	}

	private String issuePasswordResetToken(AppUser user) {
		String rawToken = authTokenService.generateToken();
		user.setPasswordResetTokenHash(authTokenService.hashToken(rawToken));
		user.setPasswordResetTokenExpiresAt(tokenExpiresAt(passwordResetTokenExpirationMinutes));
		return rawToken;
	}

	private String normalizeAndHashToken(String rawToken, String invalidTokenMessage) {
		String normalizedToken = InputNormalizationUtil.normalizeText(rawToken);
		if (normalizedToken == null) {
			log.warn("Token rejected during normalization, Reason [Blank token], Error Message [{}]",
					invalidTokenMessage);
			throw new InvalidOrExpiredTokenException(invalidTokenMessage);
		}
		return authTokenService.hashToken(normalizedToken);
	}

	private Instant tokenExpiresAt(long expirationMinutes) {
		return Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES);
	}

	private boolean isTokenExpired(Instant tokenExpiresAt) {
		return tokenExpiresAt == null || tokenExpiresAt.isBefore(Instant.now());
	}
}
