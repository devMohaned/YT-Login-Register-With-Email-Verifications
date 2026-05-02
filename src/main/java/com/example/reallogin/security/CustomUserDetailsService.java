package com.example.reallogin.security;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.reallogin.common.util.ErrorUtil;
import com.example.reallogin.common.util.InputNormalizationUtil;
import com.example.reallogin.user.model.AppUser;
import com.example.reallogin.user.repository.AppUserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final AppUserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		String normalizedEmail = InputNormalizationUtil.normalizeEmail(email);
		if (normalizedEmail == null) {
			throw new UsernameNotFoundException(ErrorUtil.Message.INVALID_CREDENTIALS);
		}

        Optional<AppUser> byEmail = userRepository.findByEmail(normalizedEmail);
        if (byEmail.isEmpty()){
            throw new UsernameNotFoundException(ErrorUtil.Message.INVALID_CREDENTIALS);
        }
        return byEmail.get();

	}
}
