package com.example.reallogin.security;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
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
public class RestAccessDeniedHandler implements AccessDeniedHandler {

	private final JsonMapper objectMapper;

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response,
			AccessDeniedException accessDeniedException) throws IOException {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String principal = authentication != null ? authentication.getName() : "anonymous";

		log.warn("Forbidden request, Path [{}], Method [{}], Principal [{}], Reason [{}]", request.getRequestURI(),
				request.getMethod(), principal, accessDeniedException.getMessage(), accessDeniedException);

		ApiErrorResponseDTO errorResponse = ApiErrorResponseDTO.of(HttpStatus.FORBIDDEN.value(),
				HttpStatus.FORBIDDEN.getReasonPhrase(), ErrorUtil.Code.FORBIDDEN,
				ErrorUtil.Message.FORBIDDEN_RESOURCE_ACCESS, request.getRequestURI());

		response.setStatus(HttpStatus.FORBIDDEN.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);

		objectMapper.writeValue(response.getOutputStream(), errorResponse);
	}
}
