package com.example.reallogin.auth.exception;

import org.springframework.http.HttpStatus;

import com.example.reallogin.common.exception.ApiException;
import com.example.reallogin.common.util.ErrorUtil;

public class EmailNotVerifiedException extends ApiException {

	public EmailNotVerifiedException() {
		super(HttpStatus.FORBIDDEN, ErrorUtil.Code.EMAIL_NOT_VERIFIED, ErrorUtil.Message.EMAIL_NOT_VERIFIED);
	}
}
