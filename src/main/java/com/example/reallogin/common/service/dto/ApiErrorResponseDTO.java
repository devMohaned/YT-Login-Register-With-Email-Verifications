package com.example.reallogin.common.service.dto;

import java.time.Instant;
import java.util.List;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorResponseDTO {

	private Instant timestamp;

	private int status;

	private String error;

	private String code;

	private String message;

	private String path;

	private List<FieldValidationErrorDTO> fieldErrors;

	public static ApiErrorResponseDTO of(int status, String error, String code, String message, String path) {
		return ApiErrorResponseDTO.builder().timestamp(Instant.now()).status(status).error(error).code(code)
				.message(message).path(path).fieldErrors(List.of()).build();
	}

	public static ApiErrorResponseDTO of(int status, String error, String code, String message, String path,
			List<FieldValidationErrorDTO> fieldErrors) {
		return ApiErrorResponseDTO.builder().timestamp(Instant.now()).status(status).error(error).code(code)
				.message(message).path(path).fieldErrors(fieldErrors).build();
	}
}
