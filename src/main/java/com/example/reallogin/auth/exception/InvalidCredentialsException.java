package com.example.reallogin.auth.exception;

import org.springframework.http.HttpStatus;

import com.example.reallogin.common.exception.ApiException;
import com.example.reallogin.common.util.ErrorUtil;

public class InvalidCredentialsException extends ApiException {

	public InvalidCredentialsException() {
		super(HttpStatus.UNAUTHORIZED, ErrorUtil.Code.INVALID_CREDENTIALS, ErrorUtil.Message.INVALID_CREDENTIALS);
	}
}
