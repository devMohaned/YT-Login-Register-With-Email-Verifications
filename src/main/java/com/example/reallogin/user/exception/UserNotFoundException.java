package com.example.reallogin.user.exception;

import org.springframework.http.HttpStatus;

import com.example.reallogin.common.exception.ApiException;

public class UserNotFoundException extends ApiException {

	public UserNotFoundException(Long userId) {
		super(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found: " + userId);
	}
}
