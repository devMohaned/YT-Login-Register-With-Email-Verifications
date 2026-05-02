package com.example.reallogin.user.service.mapper;

import org.mapstruct.Mapper;

import com.example.reallogin.user.model.AppUser;
import com.example.reallogin.user.service.dto.UserProfileResponseDTO;

@Mapper(componentModel = "spring")
public interface UserMapper {

	UserProfileResponseDTO toUserProfileResponseDTO(AppUser user);
}
