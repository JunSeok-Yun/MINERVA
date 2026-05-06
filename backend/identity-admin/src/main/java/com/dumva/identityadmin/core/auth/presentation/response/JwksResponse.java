package com.dumva.identityadmin.core.auth.presentation.response;

import com.dumva.identityadmin.core.auth.application.result.JwksResult;

import java.util.List;

public record JwksResponse(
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
    public static JwksResponse from(JwksResult result) {
        List<Jwk> keys = result.keys().stream()
                .map(jwk -> new Jwk(jwk.kty(), jwk.use(), jwk.alg(), jwk.kid(), jwk.n(), jwk.e()))
                .toList();
        return new JwksResponse(keys);
    }
}
