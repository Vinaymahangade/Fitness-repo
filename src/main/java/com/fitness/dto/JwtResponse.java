package com.fitness.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponse {

    private String token;
    private String type;
    private Long userId;
    private String email;
    private String role;
    private String fullName;

    public JwtResponse(String token, Long userId, String email, String role, String fullName) {
        this.token = token;
        this.type = "Bearer";
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.fullName = fullName;
    }
}
