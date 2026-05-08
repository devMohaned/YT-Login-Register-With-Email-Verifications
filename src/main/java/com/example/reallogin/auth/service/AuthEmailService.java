package com.example.reallogin.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.example.reallogin.common.logging.LogMaskingUtil;
import com.example.reallogin.user.model.AppUser;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthEmailService {

	private final JavaMailSender mailSender;

	@Value("${app.mail.from}")
	private String mailFrom;

	@Value("${app.mail.verification-url}")
	private String verificationUrlPrefix;

	@Value("${app.mail.reset-password-url}")
	private String resetPasswordUrlPrefix;

	public void sendVerificationEmail(AppUser user, String rawToken) {
		String verificationLink = verificationUrlPrefix + rawToken;
		String maskedEmail = LogMaskingUtil.maskEmail(user.getEmail());

		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(mailFrom);
		message.setTo(user.getEmail());
		message.setSubject("Verify your email address");
		message.setText(buildVerificationBody(user.getFullName(), verificationLink));

		try {
			mailSender.send(message);
		} catch (MailException ex) {
			log.error("Verification email failed, User ID [{}], Email [{}], Reason [{}]", user.getId(), maskedEmail,
					ex.getMessage(), ex);
			throw ex;
		}

		log.info("Verification email sent, User ID [{}], Email [{}]", user.getId(), maskedEmail);
	}

	public void sendPasswordResetEmail(AppUser user, String rawToken) {
		String resetLink = resetPasswordUrlPrefix + rawToken;
		String maskedEmail = LogMaskingUtil.maskEmail(user.getEmail());

		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(mailFrom);
		message.setTo(user.getEmail());
		message.setSubject("Reset your password");
		message.setText(buildPasswordResetBody(user.getFullName(), resetLink));

		try {
			mailSender.send(message);
		} catch (MailException ex) {
			log.error("Password reset email failed, User ID [{}], Email [{}], Reason [{}]", user.getId(), maskedEmail,
					ex.getMessage(), ex);
			throw ex;
		}

		log.info("Password reset email sent, User ID [{}], Email [{}]", user.getId(), maskedEmail);
	}

	private String buildVerificationBody(String fullName, String verificationLink) {
		return "Hi " + fullName + "," + System.lineSeparator() + System.lineSeparator()
				+ "Thanks for registering. Please verify your email by opening this link:"
				+ System.lineSeparator() + verificationLink + System.lineSeparator() + System.lineSeparator()
				+ "If you did not create this account, you can ignore this email.";
	}

	private String buildPasswordResetBody(String fullName, String resetLink) {
		return "Hi " + fullName + "," + System.lineSeparator() + System.lineSeparator()
				+ "You requested to reset your password. Use this link to continue:" + System.lineSeparator()
				+ resetLink + System.lineSeparator() + System.lineSeparator()
				+ "If you did not request this, you can ignore this email.";
	}
}
