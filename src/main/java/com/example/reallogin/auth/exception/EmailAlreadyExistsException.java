package com.example.reallogin.auth.exception;

import org.springframework.http.HttpStatus;

import com.example.reallogin.common.exception.ApiException;

public class EmailAlreadyExistsException extends ApiException {

	public EmailAlreadyExistsException(String email) {
		super(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "Email already exists: " + email);
	}
}
