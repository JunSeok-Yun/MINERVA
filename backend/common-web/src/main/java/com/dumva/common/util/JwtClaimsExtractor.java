package com.dumva.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import java.util.Base64;
import java.util.Map;

public class JwtClaimsExtractor {

    public static Claims decodeWithoutVerify(String token) throws JsonProcessingException {
        String[] parts = token.split("\\.");

        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]));

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> map = mapper.readValue(payloadJson, new TypeReference<>() {});

        Claims claims = Jwts.claims();

        claims.putAll(map);

        return claims;
    }

}
