package com.example.reallogin.auth.service.util;

import com.example.reallogin.auth.service.dto.LoginRequestDTO;
import com.example.reallogin.auth.service.dto.RegisterRequestDTO;
import com.example.reallogin.common.util.InputNormalizationUtil;

public final class AuthRequestNormalizationUtil {

	private AuthRequestNormalizationUtil() {
	}

	public static RegisterRequestDTO normalizeRegisterValues(RegisterRequestDTO request) {
		return RegisterRequestDTO.builder().fullName(InputNormalizationUtil.normalizeText(request.getFullName()))
				.email(InputNormalizationUtil.normalizeEmail(request.getEmail())).password(request.getPassword())
				.build();
	}

	public static LoginRequestDTO normalizeLoginValues(LoginRequestDTO request) {
		return LoginRequestDTO.builder().email(InputNormalizationUtil.normalizeEmail(request.getEmail()))
				.password(request.getPassword()).build();
	}

	public static String normalizeEmail(String email) {
		return InputNormalizationUtil.normalizeEmail(email);
	}
}
