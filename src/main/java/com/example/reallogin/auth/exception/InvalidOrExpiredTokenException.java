package com.example.reallogin.auth.exception;

import org.springframework.http.HttpStatus;

import com.example.reallogin.common.exception.ApiException;
import com.example.reallogin.common.util.ErrorUtil;

public class InvalidOrExpiredTokenException extends ApiException {

	public InvalidOrExpiredTokenException(String message) {
		super(HttpStatus.BAD_REQUEST, ErrorUtil.Code.INVALID_OR_EXPIRED_TOKEN, message);
	}
}
