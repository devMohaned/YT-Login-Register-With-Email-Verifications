package com.example.reallogin.auth.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {

	@Email
	@NotBlank
	private String email;

	@NotBlank
	private String password;
}
