package com.example.reallogin.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.reallogin.auth.service.AuthService;
import com.example.reallogin.auth.service.dto.ActionResponseDTO;
import com.example.reallogin.auth.service.dto.AuthResponseDTO;
import com.example.reallogin.auth.service.dto.ForgotPasswordRequestDTO;
import com.example.reallogin.auth.service.dto.LoginRequestDTO;
import com.example.reallogin.auth.service.dto.RegisterRequestDTO;
import com.example.reallogin.auth.service.dto.ResendVerificationRequestDTO;
import com.example.reallogin.auth.service.dto.ResetPasswordRequestDTO;
import com.example.reallogin.auth.service.dto.VerifyEmailRequestDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;

	@PostMapping("/register")
	public ResponseEntity<ActionResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
		ActionResponseDTO response = authService.register(request);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
		AuthResponseDTO response = authService.login(request);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/verify-email")
	public ResponseEntity<ActionResponseDTO> verifyEmail(@Valid @RequestBody VerifyEmailRequestDTO request) {
		ActionResponseDTO response = authService.verifyEmail(request);

		return ResponseEntity.ok(response);
	}

	@GetMapping("/verify-email")
	public ResponseEntity<ActionResponseDTO> verifyEmailByLink(@RequestParam("token") String token) {
		ActionResponseDTO response = authService.verifyEmailToken(token);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/resend-verification")
	public ResponseEntity<ActionResponseDTO> resendVerification(
			@Valid @RequestBody ResendVerificationRequestDTO request) {
		ActionResponseDTO response = authService.resendVerificationEmail(request);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/forgot-password")
	public ResponseEntity<ActionResponseDTO> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO request) {
		ActionResponseDTO response = authService.forgotPassword(request);

		return ResponseEntity.ok(response);
	}

	@PostMapping("/reset-password")
	public ResponseEntity<ActionResponseDTO> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
		ActionResponseDTO response = authService.resetPassword(request);

		return ResponseEntity.ok(response);
	}
}
