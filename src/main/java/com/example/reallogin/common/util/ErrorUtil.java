package com.example.reallogin.common.util;

public final class ErrorUtil {

	private ErrorUtil() {
	}

	public static final class Code {
		public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
		public static final String EMAIL_ALREADY_EXISTS = "EMAIL_ALREADY_EXISTS";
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
