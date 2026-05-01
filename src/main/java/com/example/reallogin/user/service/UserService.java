package com.example.reallogin.user.service;

import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import com.example.reallogin.common.logging.LoggingConstants;
import com.example.reallogin.user.exception.UserNotFoundException;
import com.example.reallogin.user.model.AppUser;
import com.example.reallogin.user.repository.AppUserRepository;
import com.example.reallogin.user.service.dto.UserProfileResponseDTO;
import com.example.reallogin.user.service.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

	private final AppUserRepository userRepository;
	private final UserMapper userMapper;

	public UserProfileResponseDTO getCurrentUser(Long userId) {
		MDC.put(LoggingConstants.USER_ID, String.valueOf(userId));

		log.info("Current user profile requested, User ID [{}]", userId);

		AppUser user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

		log.info("Current user profile loaded successfully, User ID [{}]", userId);

		return userMapper.toUserProfileResponseDTO(user);
	}
}
