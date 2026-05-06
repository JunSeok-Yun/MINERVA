package com.dumva.gateway.filter;

import com.dumva.gateway.authentication.jwt.JwtValidator;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter implements WebFilter, Ordered {
    private final JwtValidator validator;
    private static final String BEARER = "Bearer ";
    private static final List<String> EXCLUDE_PATHS = List.of(
            "/api/v1/auth/google/oauth",
            "/**"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) { // WebFilterChain 사용
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().toString();

        log.info("[JWT FILTER] 요청 시작: {} {}", method, path);

        if (EXCLUDE_PATHS.stream().anyMatch(path::startsWith)) {
            log.info("[JWT FILTER] 제외 경로: {}", path);
            return chain.filter(exchange);
        }

        String token = extractToken(exchange);
        if (token == null) {
            log.warn("[JWT FILTER] Authorization 헤더 없음 또는 Bearer 토큰 없음");
            return chain.filter(exchange);
        }

        log.info("[JWT FILTER] JWT 토큰 존재, 검증 시작");

        return validator.validate(token)
            .flatMap(payload -> {
                log.info("[JWT FILTER] JWT 검증 성공");
                log.info("[JWT PAYLOAD RAW]: {}", payload);

                JsonNode claims = payload.get("jwtClaims");
                if (claims == null) {
                    log.warn("[JWT FILTER] jwtClaims 없음");
                    return unauthorized(exchange);
                }

                Authentication auth = new UsernamePasswordAuthenticationToken(claims, null,
                        List.of(new SimpleGrantedAuthority(claims.has("role") ? claims.get("role").asText() : "ROLE_UNKNOWN")));

                log.info("[JWT FILTER] SecurityContext 설정 완료, 다음 필터로 진행");
                return chain.filter(exchange)
                        .contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
            })
            .doOnError(e -> log.error("[JWT FILTER] 검증 중 예외 발생", e))
            .onErrorResume(e -> unauthorized(exchange));
    }


    @Override
    public int getOrder() {
        return 0;
    }

    private String extractToken(ServerWebExchange exchange) {
        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth != null && auth.startsWith(BEARER)) return auth.substring(BEARER.length());
        return null;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }
}