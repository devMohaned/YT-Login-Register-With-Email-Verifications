package com.example.reallogin.auth.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.reallogin.auth.service.dto.AuthResponseDTO;
import com.example.reallogin.auth.service.dto.RegisterRequestDTO;
import com.example.reallogin.user.model.AppUser;

@Mapper(componentModel = "spring")
public interface AuthMapper {

	@Mapping(target = "password", source = "encodedPassword")
	@Mapping(target = "role", constant = "ROLE_USER")
	AppUser toAppUser(RegisterRequestDTO request, String encodedPassword);

	@Mapping(target = "tokenType", constant = "Bearer")
	AuthResponseDTO toAuthResponseDTO(String accessToken, long expiresInMinutes);
}
