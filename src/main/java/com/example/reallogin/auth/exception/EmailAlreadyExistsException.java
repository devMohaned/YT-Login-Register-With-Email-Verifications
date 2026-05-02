package com.example.reallogin.auth.exception;

import org.springframework.http.HttpStatus;

import com.example.reallogin.common.exception.ApiException;
import com.example.reallogin.common.util.ErrorUtil;

public class EmailAlreadyExistsException extends ApiException {

	public EmailAlreadyExistsException(String email) {
		super(HttpStatus.CONFLICT, ErrorUtil.Code.EMAIL_ALREADY_EXISTS, ErrorUtil.Message.emailAlreadyExists(email));
	}
}
