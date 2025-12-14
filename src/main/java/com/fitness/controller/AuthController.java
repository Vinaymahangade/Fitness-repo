package com.fitness.controller;

import com.fitness.dto.ApiResponse;
import com.fitness.dto.AuthRequest;
import com.fitness.dto.JwtResponse;
import com.fitness.dto.SignupRequest;
import com.fitness.service.AuthService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	// ================= SIGNUP =================
	@PostMapping("/signup")
	public ResponseEntity<ApiResponse<JwtResponse>> signup(@Valid @RequestBody SignupRequest request) {

		log.info("Signup request for email: {}", request.getEmail());

		ResponseEntity<JwtResponse> serviceResponse = authService.signup(request);

		if (serviceResponse.getStatusCode().is2xxSuccessful()) {
			return ResponseEntity.status(serviceResponse.getStatusCode())
					.body(ApiResponse.ok(serviceResponse.getBody(), "Signup successful"));
		}

		return ResponseEntity.status(serviceResponse.getStatusCode()).body(ApiResponse.error("Signup failed"));
	}

	// ================= LOGIN =================
	@PostMapping("/login")
	public ResponseEntity<ApiResponse<JwtResponse>> login(@Valid @RequestBody AuthRequest request) {

		log.info("Login request for email: {}", request.getEmail());

		ResponseEntity<JwtResponse> serviceResponse = authService.login(request);

		if (serviceResponse.getStatusCode().is2xxSuccessful()) {
			return ResponseEntity.status(serviceResponse.getStatusCode())
					.body(ApiResponse.ok(serviceResponse.getBody(), "Login successful"));
		}

		return ResponseEntity.status(serviceResponse.getStatusCode())
				.body(ApiResponse.error("Invalid email or password"));
	}
}
