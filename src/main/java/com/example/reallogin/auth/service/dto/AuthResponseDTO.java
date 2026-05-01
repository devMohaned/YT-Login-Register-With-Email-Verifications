package com.example.reallogin.auth.service.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {

	private String accessToken;

	private String tokenType;

	private long expiresInMinutes;
}
