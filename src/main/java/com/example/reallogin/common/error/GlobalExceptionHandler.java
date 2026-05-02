package com.example.reallogin.common.error;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.example.reallogin.auth.exception.InvalidCredentialsException;
import com.example.reallogin.common.exception.ApiException;
import com.example.reallogin.common.service.dto.ApiErrorResponseDTO;
import com.example.reallogin.common.service.dto.FieldValidationErrorDTO;
import com.example.reallogin.common.util.ErrorUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ApiErrorResponseDTO> handleApiException(ApiException ex, HttpServletRequest request) {
		log.warn("API exception occurred, Code [{}], Status [{}], Path [{}], Reason [{}]", ex.getCode(),
				ex.getStatus().value(), request.getRequestURI(), ex.getMessage(), ex);

		ApiErrorResponseDTO response = ApiErrorResponseDTO.of(ex.getStatus().value(), ex.getStatus().getReasonPhrase(),
				ex.getCode(), ex.getMessage(), request.getRequestURI());

		return ResponseEntity.status(ex.getStatus()).body(response);
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ApiErrorResponseDTO> handleBadCredentials(BadCredentialsException ex,
			HttpServletRequest request) {
		InvalidCredentialsException invalidCredentialsException = new InvalidCredentialsException();

		log.warn("Bad credentials, Path [{}], Code [{}], Reason [{}]", request.getRequestURI(),
				invalidCredentialsException.getCode(), ex.getMessage(), ex);

		ApiErrorResponseDTO response = ApiErrorResponseDTO.of(HttpStatus.UNAUTHORIZED.value(),
				HttpStatus.UNAUTHORIZED.getReasonPhrase(), invalidCredentialsException.getCode(),
				invalidCredentialsException.getMessage(), request.getRequestURI());

		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponseDTO> handleValidationException(MethodArgumentNotValidException ex,
			HttpServletRequest request) {
		List<FieldValidationErrorDTO> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> FieldValidationErrorDTO.builder().field(error.getField())
						.message(error.getDefaultMessage()).build())
				.toList();

		log.warn("Validation failed, Path [{}], Field Error Count [{}], Reason [{}]", request.getRequestURI(),
				fieldErrors.size(), ex.getMessage(), ex);

		ApiErrorResponseDTO response = ApiErrorResponseDTO.of(HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(), ErrorUtil.Code.VALIDATION_FAILED,
				ErrorUtil.Message.REQUEST_VALIDATION_FAILED,
				request.getRequestURI(), fieldErrors);

		return ResponseEntity.badRequest().body(response);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiErrorResponseDTO> handleConstraintViolationException(ConstraintViolationException ex,
			HttpServletRequest request) {
		List<FieldValidationErrorDTO> fieldErrors = ex.getConstraintViolations().stream()
				.map(violation -> FieldValidationErrorDTO.builder().field(violation.getPropertyPath().toString())
						.message(violation.getMessage()).build())
				.toList();

		log.warn("Constraint validation failed, Path [{}], Field Error Count [{}], Reason [{}]",
				request.getRequestURI(), fieldErrors.size(), ex.getMessage(), ex);

		ApiErrorResponseDTO response = ApiErrorResponseDTO.of(HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(), ErrorUtil.Code.VALIDATION_FAILED,
				ErrorUtil.Message.REQUEST_VALIDATION_FAILED,
				request.getRequestURI(), fieldErrors);

		return ResponseEntity.badRequest().body(response);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiErrorResponseDTO> handleDataIntegrityViolation(DataIntegrityViolationException ex,
			HttpServletRequest request) {
		log.warn("Data integrity violation, Path [{}], Exception Type [{}], Reason [{}]", request.getRequestURI(),
				ex.getClass().getSimpleName(), ex.getMessage(), ex);

		ApiErrorResponseDTO response = ApiErrorResponseDTO.of(HttpStatus.CONFLICT.value(),
				HttpStatus.CONFLICT.getReasonPhrase(), ErrorUtil.Code.DATA_INTEGRITY_VIOLATION,
				ErrorUtil.Message.REQUEST_CONFLICTS_WITH_EXISTING_DATA, request.getRequestURI());

		return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiErrorResponseDTO> handleNoResourceFound(NoResourceFoundException ex,
			HttpServletRequest request) {
		log.warn("Resource not found, Path [{}], Reason [{}]", request.getRequestURI(), ex.getMessage(), ex);

		ApiErrorResponseDTO response = ApiErrorResponseDTO.of(HttpStatus.NOT_FOUND.value(),
				HttpStatus.NOT_FOUND.getReasonPhrase(), ErrorUtil.Code.RESOURCE_NOT_FOUND,
				ErrorUtil.Message.RESOURCE_NOT_FOUND,
				request.getRequestURI());

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponseDTO> handleGenericException(Exception ex, HttpServletRequest request) {
		log.error("Unexpected server error, Path [{}], Exception Type [{}], Reason [{}]", request.getRequestURI(),
				ex.getClass().getSimpleName(), ex.getMessage(), ex);

		ApiErrorResponseDTO response = ApiErrorResponseDTO.of(HttpStatus.INTERNAL_SERVER_ERROR.value(),
				HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), ErrorUtil.Code.INTERNAL_SERVER_ERROR,
				ErrorUtil.Message.UNEXPECTED_SERVER_ERROR,
				request.getRequestURI());

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	}
}
