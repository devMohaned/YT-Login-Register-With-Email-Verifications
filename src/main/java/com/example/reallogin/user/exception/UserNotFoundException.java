package com.example.reallogin.user.exception;

import org.springframework.http.HttpStatus;

import com.example.reallogin.common.exception.ApiException;
import com.example.reallogin.common.util.ErrorUtil;

public class UserNotFoundException extends ApiException {

	public UserNotFoundException(Long userId) {
		super(HttpStatus.NOT_FOUND, ErrorUtil.Code.USER_NOT_FOUND, ErrorUtil.Message.userNotFound(userId));
	}
}
