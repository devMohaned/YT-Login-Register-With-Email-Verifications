package com.example.reallogin.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.reallogin.user.service.UserService;
import com.example.reallogin.user.service.dto.UserProfileResponseDTO;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@GetMapping("/me")
	public ResponseEntity<UserProfileResponseDTO> me(Authentication authentication) {
		Long userId = Long.valueOf(authentication.getName());
		UserProfileResponseDTO response = userService.getCurrentUser(userId);

		return ResponseEntity.ok(response);
	}
}
