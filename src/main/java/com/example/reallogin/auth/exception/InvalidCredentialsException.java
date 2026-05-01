package com.example.reallogin.auth.exception;

import org.springframework.http.HttpStatus;

import com.example.reallogin.common.exception.ApiException;

public class InvalidCredentialsException extends ApiException {

	public InvalidCredentialsException() {
		super(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password");
	}
}
