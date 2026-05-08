package com.example.reallogin.common.util;

public final class ErrorUtil {

	private ErrorUtil() {
	}

	public static final class Code {
		public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
		public static final String EMAIL_ALREADY_EXISTS = "EMAIL_ALREADY_EXISTS";
		public static final String EMAIL_NOT_VERIFIED = "EMAIL_NOT_VERIFIED";
		public static final String INVALID_OR_EXPIRED_TOKEN = "INVALID_OR_EXPIRED_TOKEN";
		public static final String USER_NOT_FOUND = "USER_NOT_FOUND";
		public static final String UNAUTHORIZED = "UNAUTHORIZED";
		public static final String FORBIDDEN = "FORBIDDEN";
		public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
		public static final String DATA_INTEGRITY_VIOLATION = "DATA_INTEGRITY_VIOLATION";
		public static final String RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND";
		public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";

		private Code() {
		}
	}

	public static final class Message {
		public static final String INVALID_CREDENTIALS = "Invalid email or password";
		public static final String EMAIL_NOT_VERIFIED = "Email is not verified";
		public static final String VERIFICATION_EMAIL_SENT = "Verification email sent. Please check your inbox.";
		public static final String EMAIL_VERIFIED_SUCCESSFULLY = "Email verified successfully. You can now log in.";
		public static final String FORGOT_PASSWORD_EMAIL_SENT = "If an account exists for this email, a reset link has been sent.";
		public static final String PASSWORD_RESET_SUCCESS = "Password reset successfully.";
		public static final String EMAIL_ALREADY_VERIFIED = "Email is already verified.";
		public static final String INVALID_OR_EXPIRED_VERIFICATION_TOKEN = "Verification token is invalid or expired.";
		public static final String INVALID_OR_EXPIRED_RESET_TOKEN = "Reset token is invalid or expired.";
		public static final String REQUEST_VALIDATION_FAILED = "Request validation failed";
		public static final String REQUEST_CONFLICTS_WITH_EXISTING_DATA = "Request conflicts with existing data";
		public static final String RESOURCE_NOT_FOUND = "Resource not found";
		public static final String UNEXPECTED_SERVER_ERROR = "Unexpected server error";
		public static final String AUTHENTICATION_REQUIRED = "Authentication is required to access this resource";
		public static final String FORBIDDEN_RESOURCE_ACCESS = "You do not have permission to access this resource";

		public static final String JWT_USER_REQUIRED = "User is required";
		public static final String JWT_USER_ID_REQUIRED = "User ID is required to generate JWT";
		public static final String JWT_USER_EMAIL_REQUIRED = "User email is required to generate JWT";
		public static final String JWT_ISSUER_MISSING = "JWT issuer configuration is missing";
		public static final String JWT_EXPIRATION_INVALID = "JWT expiration-minutes must be greater than zero";
		public static final String JWT_ALGORITHM_MISSING = "JWT algorithm configuration is missing";

		private static final String SUPPORTED_JWT_ALGORITHMS = "HmacSHA256, HmacSHA384, HmacSHA512, HS256, HS384, HS512";

		private Message() {
		}

		public static String emailAlreadyExists(String email) {
			return "Email already exists: " + email;
		}

		public static String userNotFound(Long userId) {
			return "User not found: " + userId;
		}

		public static String unsupportedJwtAlgorithm(String configuredAlgorithm) {
			return "Unsupported JWT algorithm: " + configuredAlgorithm + ". Supported values: "
					+ SUPPORTED_JWT_ALGORITHMS;
		}
	}
}
