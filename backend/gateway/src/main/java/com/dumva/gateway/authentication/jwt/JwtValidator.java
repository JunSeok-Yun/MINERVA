package com.dumva.gateway.authentication.jwt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class JwtValidator {

    private final JwksProvider jwksProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();


    public Mono<JsonNode> validate(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Mono.error(new RuntimeException("JWT 형식이 잘못되었습니다"));
        }

        JsonNode header = parseJson(parts[0]);
        JsonNode payload = parseJson(parts[1]);

        String kid = header.get("kid").asText();

        // jwksProvider에서 PublicKey를 가져옴
        return jwksProvider.getKeyByKid(kid)
            .flatMap(key -> {
                // 서명 검증 로직 실행
                try {
                    if (!verifySignature(parts, key)) {
                        log.error("[JWT] 검증 실패");
                        return Mono.error(new RuntimeException());
                    }
                } catch (Exception e) {
                    return Mono.error(new RuntimeException(e));
                }

                log.debug("[JWT] 검증 성공");
                return Mono.just(payload);
            })
            // getKeyByKid에서 키를 못찾거나 통신 오류 발생
            .onErrorMap(e -> new RuntimeException("JWT validation failed: " + e.getMessage(), e));
    }

    private JsonNode parseJson(String base64Url) {
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(base64Url);
            return objectMapper.readTree(decoded);
        } catch (IOException e) {
            log.error("[JSON PARSE] {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private boolean verifySignature(String[] parts, PublicKey publicKey) throws Exception {
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initVerify(publicKey);
        sig.update((parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8));
        return sig.verify(Base64.getUrlDecoder().decode(parts[2]));
    }
}