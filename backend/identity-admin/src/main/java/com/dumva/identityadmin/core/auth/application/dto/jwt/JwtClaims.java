package com.dumva.identityadmin.core.auth.application.dto.jwt;

import lombok.Builder;

@Builder
public record JwtClaims (
    String email,
    String name,
    String role,
    Long id
) {
}
