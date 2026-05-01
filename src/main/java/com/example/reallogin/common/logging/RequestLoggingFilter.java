package com.example.reallogin.common.logging;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

	private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
	private static final String USER_FLOW_ID_HEADER = "X-User-Flow-Id";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String correlationId = getOrCreateHeaderValue(request, CORRELATION_ID_HEADER);
		String userFlowId = getOrCreateHeaderValue(request, USER_FLOW_ID_HEADER);

		MDC.put(LoggingConstants.CORRELATION_ID, correlationId);
		MDC.put(LoggingConstants.USER_FLOW_ID, userFlowId);

		response.setHeader(CORRELATION_ID_HEADER, correlationId);
		response.setHeader(USER_FLOW_ID_HEADER, userFlowId);

		long startTime = System.currentTimeMillis();

		try {
			log.debug("HTTP request started, Method [{}], URI [{}], Correlation ID [{}], User Flow ID [{}]",
					request.getMethod(), request.getRequestURI(), correlationId, userFlowId);

			filterChain.doFilter(request, response);
		} finally {
			long durationMs = System.currentTimeMillis() - startTime;

			log.info(
					"HTTP request completed, Method [{}], URI [{}], Status [{}], Duration Ms [{}], Correlation ID [{}], User Flow ID [{}]",
					request.getMethod(), request.getRequestURI(), response.getStatus(), durationMs, correlationId,
					userFlowId);

			MDC.remove(LoggingConstants.CORRELATION_ID);
			MDC.remove(LoggingConstants.USER_FLOW_ID);
			MDC.remove(LoggingConstants.USER_ID);
			MDC.remove(LoggingConstants.EMAIL);
		}
	}

	private String getOrCreateHeaderValue(HttpServletRequest request, String headerName) {
		String value = request.getHeader(headerName);

		if (value == null || value.isBlank()) {
			return UUID.randomUUID().toString();
		}

		return value;
	}
}
