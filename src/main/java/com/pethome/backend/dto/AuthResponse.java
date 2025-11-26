package com.pethome.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String type;
    private String id;
    private String email;
    private String name;
    private String role;

    public static AuthResponse build(String token, String id, String email, String name, String role) {
        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .id(id)
                .email(email)
                .name(name)
                .role(role)
                .build();
    }
}
