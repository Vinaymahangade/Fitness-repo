package com.fitness.service;

import com.fitness.dto.AuthRequest;
import com.fitness.dto.JwtResponse;
import com.fitness.dto.SignupRequest;
import org.springframework.http.ResponseEntity;

public interface AuthService {

    ResponseEntity<JwtResponse> signup(SignupRequest request);

    ResponseEntity<JwtResponse> login(AuthRequest request);

    ResponseEntity<String> validateTokenAndGetUserId(String token);
}
