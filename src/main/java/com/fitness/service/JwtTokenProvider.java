package com.fitness.service;

import io.jsonwebtoken.Claims;

public interface JwtTokenProvider {

    String generateToken(Long userId, String email, String role);

    String getUserIdFromToken(String token);

    String getEmailFromToken(String token);

    String getRoleFromToken(String token);

    Claims getAllClaimsFromToken(String token);

    boolean isTokenValid(String token);
}
