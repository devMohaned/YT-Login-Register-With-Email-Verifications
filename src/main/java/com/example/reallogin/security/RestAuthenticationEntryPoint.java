package com.example.reallogin.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.example.reallogin.common.service.dto.ApiErrorResponseDTO;
import com.example.reallogin.common.util.ErrorUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final JsonMapper objectMapper;

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {
		log.warn("Unauthorized request, Path [{}], Method [{}], Reason [{}]", request.getRequestURI(),
				request.getMethod(), authException.getMessage(), authException);

		ApiErrorResponseDTO errorResponse = ApiErrorResponseDTO.of(HttpStatus.UNAUTHORIZED.value(),
				HttpStatus.UNAUTHORIZED.getReasonPhrase(), ErrorUtil.Code.UNAUTHORIZED,
				ErrorUtil.Message.AUTHENTICATION_REQUIRED, request.getRequestURI());

		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);

		objectMapper.writeValue(response.getOutputStream(), errorResponse);
	}
}
