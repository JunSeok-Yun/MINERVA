package com.dumva.identityadmin.core.auth.application;

import com.dumva.identityadmin.core.auth.application.dto.jwt.JwtClaims;
import com.dumva.identityadmin.global.utils.RsaKeyUtil;
import com.dumva.identityadmin.core.user.domain.entity.Users;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JwtProvider {
    @Value("${spring.security.jwt.access.expiration}")
    private long jwtAccessExpiration;
    private final RsaKeyUtil rsaKeyUtil;


    public String issueTokens(Long id, String name, String email, Users.Role role) {
        long currentTime = System.currentTimeMillis();
        Date expirationDate = new Date(currentTime + jwtAccessExpiration);

        Map<String, Object> claims = new HashMap<>();
        JwtClaims jwtClaims = JwtClaims.builder()
                .id(id)
                .name(name)
                .email(email)
                .role(role.name())
                .build();
        claims.put("jwtClaims", jwtClaims);

        String kid = rsaKeyUtil.getKeyId();

        return generateToken(expirationDate, claims, kid);
    }

    private String generateToken(Date expiration, Map<String,Object> claims, String kid) {
        PrivateKey secretKey = rsaKeyUtil.getPrivateKey();

        return Jwts.builder()
                .setHeaderParam("kid", kid)
                .setClaims(claims)
                .setExpiration(expiration)
                .signWith(secretKey, SignatureAlgorithm.RS256)
                .compact();
    }
}
