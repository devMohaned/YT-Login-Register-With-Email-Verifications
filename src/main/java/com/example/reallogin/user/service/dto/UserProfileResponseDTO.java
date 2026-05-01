package com.example.reallogin.user.service.dto;

import com.example.reallogin.user.model.Role;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponseDTO {

	private Long id;

	private String fullName;

	private String email;

	private Role role;
}
