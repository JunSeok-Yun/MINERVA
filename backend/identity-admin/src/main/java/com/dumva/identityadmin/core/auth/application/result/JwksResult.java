package com.dumva.identityadmin.core.auth.application.result;

import java.util.List;

public record JwksResult(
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
        public static Jwk createRSAJwk(String kid, String n, String e) {
            return new Jwk("RSA", "sig", "RS256", kid, n, e);
        }
    }

    public static JwksResult create(List<JwksResult.Jwk> keys) {
        return new JwksResult(keys);
    }

    public void addJwk(JwksResult.Jwk jwk) {
        keys.add(jwk);
    }
}
