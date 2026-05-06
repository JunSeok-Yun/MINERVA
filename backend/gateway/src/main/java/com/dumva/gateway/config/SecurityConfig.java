package com.dumva.gateway.config;

import com.dumva.gateway.filter.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtAuthFilter jwtFilter;

    private static final String[] FREE_AUTHENTICATED = {
            "/**", "/api/users/spec/**"
    };
    private static final String[] LEANER_AUTHENTICATED = {
            "",
    };
    private static final String[] CANDIDATE_AUTHENTICATED = {
            "",
    };
    private static final String[] COMPANY_AUTHENTICATED = {
            "",
    };
    private static final String[] ADMIN_AUTHENTICATED = {
            "",
    };


    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            // security 기본 인증 비활성화
            .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
            .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
            .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
            .logout(ServerHttpSecurity.LogoutSpec::disable)
            .authorizeExchange(exchanges -> exchanges
                    // 인증 제외 경로
                    .pathMatchers(FREE_AUTHENTICATED).permitAll()
                    // 권한 검사 필요
                    .pathMatchers(LEANER_AUTHENTICATED).hasRole("LEANER")
                    .pathMatchers(CANDIDATE_AUTHENTICATED).hasRole("CANDIDATE")
                    .pathMatchers(COMPANY_AUTHENTICATED).hasRole("COMPANY")
                    .pathMatchers(ADMIN_AUTHENTICATED).hasRole("ADMIN")
                    // 나머지 모든 요청은 인증 필요
                    .anyExchange().authenticated()
            )
            .exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint((exchange, e) -> {
                        // 401 Unauthorized 응답만 반환하도록 설정
                        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                        return Mono.empty();
                    })
            )

            .addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION)
            .build();
    }
}