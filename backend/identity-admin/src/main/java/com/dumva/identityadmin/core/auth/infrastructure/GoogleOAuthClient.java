package com.dumva.identityadmin.core.auth.infrastructure;

import com.dumva.identityadmin.core.auth.application.dto.oauth.GoogleToken;
import com.dumva.identityadmin.core.auth.application.dto.oauth.GoogleUserInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleOAuthClient {
    private final RestTemplate restTemplate;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;
    @Value("${spring.security.oauth2.client.registration.google.client-secret}")
    private String clientSecret;
    @Value("${spring.security.oauth2.client.registration.google.redirect-uri}")
    private String redirectUrlendPoint;

    public GoogleToken getGoogleToken(String code, String origin) {
        log.info("[GoogleOAuthClient] getGoogleToken 호출, code={}", code);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        String redirectUrl = origin + redirectUrlendPoint;

        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("code", code);
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("redirect_uri",redirectUrl);
        params.add("grant_type", "authorization_code");

        log.info("[GoogleOAuthClient] 토큰 요청 파라미터: {}", params);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params,headers);
        String tokenUrl = "https://oauth2.googleapis.com/token";
        ResponseEntity<GoogleToken> response = restTemplate.exchange(
                tokenUrl,
                HttpMethod.POST,
                request,
                GoogleToken.class
        );

        log.info("[GoogleOAuthClient] 토큰 요청 완료, 상태: {}", response.getStatusCode());
        log.info("[GoogleOAuthClient] 토큰 응답 바디: {}", response.getBody());

        return response.getBody();
    }

    public GoogleUserInfo getUserInfo(String token){
        log.info("[GoogleOAuthClient] getUserInfo 호출, token={}", token);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization","Bearer "+token);

        log.info("[GoogleOAuthClient] userinfo 요청 헤더: {}", headers);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(headers);
        String userInfoUrl = "https://openidconnect.googleapis.com/v1/userinfo";
        ResponseEntity<GoogleUserInfo> response = restTemplate.exchange(
                userInfoUrl,
                HttpMethod.GET,
                request,
                GoogleUserInfo.class
        );

        log.info("[GoogleOAuthClient] 사용자 정보 요청 완료, 상태: {}", response.getStatusCode());
        log.info("[GoogleOAuthClient] 사용자 정보 응답 바디: {}", response.getBody());

        return response.getBody();
    }
}
