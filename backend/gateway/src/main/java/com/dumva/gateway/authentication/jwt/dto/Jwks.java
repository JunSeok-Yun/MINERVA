package com.dumva.gateway.authentication.jwt.dto;

import java.util.List;

public record Jwks(
        List<Jwk> keys
) {
    public record Jwk(
            String kty,
            String use,
            String alg,
            String kid,
            String n,
            String e
    ) {
    }
}