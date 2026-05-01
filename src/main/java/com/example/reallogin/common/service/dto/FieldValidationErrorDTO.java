package com.example.reallogin.common.service.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FieldValidationErrorDTO {

	private String field;

	private String message;
}
