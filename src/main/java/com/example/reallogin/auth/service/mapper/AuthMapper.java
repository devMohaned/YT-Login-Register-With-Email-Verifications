package com.example.reallogin.auth.service.mapper;

import org.springframework.stereotype.Component;

import com.example.reallogin.auth.service.dto.AuthResponseDTO;
import com.example.reallogin.auth.service.dto.RegisterRequestDTO;
import com.example.reallogin.user.model.AppUser;
import com.example.reallogin.user.model.Role;

@Component
public class AuthMapper {

	public AppUser toAppUser(RegisterRequestDTO request, String encodedPassword) {
		return AppUser.builder().fullName(request.getFullName()).email(request.getEmail()).password(encodedPassword)
				.role(Role.ROLE_USER).build();
	}

	public AuthResponseDTO toAuthResponseDTO(String accessToken, long expiresInMinutes) {
		return AuthResponseDTO.builder().accessToken(accessToken).tokenType("Bearer").expiresInMinutes(expiresInMinutes)
				.build();
	}
}
