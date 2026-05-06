package com.dumva.gateway.authentication.jwt;

import com.dumva.gateway.authentication.jwt.dto.Jwks;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class JwksProvider {

    @Value("${backend.base.url.user-service}")
    private String userServiceBaseUrl;

    @Value("${backend.jwks.path}")
    private String jwksPath;

    private final WebClient webClient = WebClient.create();
    private final Map<String, PublicKey> cache = new ConcurrentHashMap<>();

    public Mono<PublicKey> getKeyByKid(String kid) {
        log.info("[JWK KID CACHE] {} : {}", cache.containsKey(kid), kid);
        if (cache.containsKey(kid)) {
            return Mono.just(cache.get(kid));
        }

        return webClient.get()
            .uri(userServiceBaseUrl+jwksPath)
            .retrieve()
            .bodyToMono(Jwks.class)
            .flatMap(body -> {
                for (Jwks.Jwk jwk : body.keys()) {
                    try {
                        BigInteger n = new BigInteger(1, Base64.getUrlDecoder().decode(jwk.n()));
                        BigInteger e = new BigInteger(1, Base64.getUrlDecoder().decode(jwk.e()));
                        PublicKey key = KeyFactory.getInstance("RSA")
                                .generatePublic(new RSAPublicKeySpec(n, e));
                        // RSA 공개키를 cache에 관리, 찾으려는 key와 일치하면 반환
                        cache.put(kid, key);
                        log.info("[NEW JWK SAVE] key: {}", kid);
                        if (kid.equals(jwk.kid())) {
                            return Mono.just(key);
                        }
                    } catch (Exception ex) {
                        return Mono.error(ex);
                    }
                }
                return Mono.error(new RuntimeException());
            });
    }
}