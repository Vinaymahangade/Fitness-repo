package com.fitness.service.impl;

import com.fitness.dto.AuthRequest;
import com.fitness.dto.JwtResponse;
import com.fitness.dto.SignupRequest;
import com.fitness.entity.Trainer;
import com.fitness.entity.User;
import com.fitness.repository.TrainerRepository;
import com.fitness.repository.UserRepository;
import com.fitness.service.AuthService;
import com.fitness.service.JwtTokenProvider;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

	@Autowired
	private final UserRepository userRepository;

	private final TrainerRepository trainerRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtTokenProvider jwtTokenProvider;

	public AuthServiceImpl(UserRepository userRepository, TrainerRepository trainerRepository,
			PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider) {
		this.userRepository = userRepository;
		this.trainerRepository = trainerRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtTokenProvider = jwtTokenProvider;
	}

	// ================= SIGNUP =================
	@Override
	public ResponseEntity<JwtResponse> signup(SignupRequest request) {

		log.info("Signup request for email: {}", request.getEmail());

		if (userRepository.existsByEmail(request.getEmail())) {
			log.warn("Email already registered: {}", request.getEmail());
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}

		User.UserRole role;
		try {
			role = User.UserRole.valueOf(request.getRole().toUpperCase());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
		}

		// Create USER
		User user = User.builder().fullName(request.getFullName()).email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword())).role(role).build();

		User savedUser = userRepository.save(user);

		// If TRAINER → create trainer profile
		if (role == User.UserRole.TRAINER) {

			if (trainerRepository.existsByEmail(request.getEmail())) {
				return ResponseEntity.status(HttpStatus.CONFLICT).build();
			}

			Trainer trainer = Trainer.builder().fullName(savedUser.getFullName()).email(savedUser.getEmail())
					.user(savedUser) // recommended mapping
					.build();

			trainerRepository.save(trainer);
		}

		String token = jwtTokenProvider.generateToken(savedUser.getId(), savedUser.getEmail(),
				savedUser.getRole().name());

		JwtResponse response = new JwtResponse(token, savedUser.getId(), savedUser.getEmail(),
				savedUser.getRole().name(), savedUser.getFullName());

		log.info("Signup successful for email: {}", savedUser.getEmail());

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// ================= LOGIN =================
	@Override
	public ResponseEntity<JwtResponse> login(AuthRequest request) {

		log.info("Login attempt for email: {}", request.getEmail());

		User user = userRepository.findByEmail(request.getEmail()).orElse(null);

		if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			log.warn("Invalid login attempt for email: {}", request.getEmail());
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole().name());

		JwtResponse response = new JwtResponse(token, user.getId(), user.getEmail(), user.getRole().name(),
				user.getFullName());

		log.info("Login successful for email: {}", user.getEmail());

		return ResponseEntity.ok(response);
	}

	// ================= TOKEN VALIDATION =================
	@Override
	public ResponseEntity<String> validateTokenAndGetUserId(String token) {

		try {
			if (token.startsWith("Bearer ")) {
				token = token.substring(7);
			}

			String userId = jwtTokenProvider.getUserIdFromToken(token);
			return ResponseEntity.ok(userId);

		} catch (Exception e) {
			log.error("Invalid token", e);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
		}
	}
}
