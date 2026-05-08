package com.example.reallogin.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.reallogin.user.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByEmail(String email);

	Optional<AppUser> findByEmailVerificationTokenHash(String emailVerificationTokenHash);

	Optional<AppUser> findByPasswordResetTokenHash(String passwordResetTokenHash);

	boolean existsByEmail(String email);
}
