package com.example.reallogin.user.service.mapper;

import org.springframework.stereotype.Component;

import com.example.reallogin.user.model.AppUser;
import com.example.reallogin.user.service.dto.UserProfileResponseDTO;

@Component
public class UserMapper {

	public UserProfileResponseDTO toUserProfileResponseDTO(AppUser user) {
		return UserProfileResponseDTO.builder().id(user.getId()).fullName(user.getFullName()).email(user.getEmail())
				.role(user.getRole()).build();
	}
}
