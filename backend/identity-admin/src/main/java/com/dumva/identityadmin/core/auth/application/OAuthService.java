package com.dumva.identityadmin.core.auth.application;

import com.dumva.identityadmin.core.auth.application.dto.oauth.GoogleToken;
import com.dumva.identityadmin.core.auth.application.dto.oauth.GoogleUserInfo;
import com.dumva.identityadmin.core.auth.infrastructure.GoogleOAuthClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class OAuthService {
    private final GoogleOAuthClient googleOAuthClient;

    public GoogleUserInfo loginWithGoogle(String code, String origin) {
        String decodedCode = URLDecoder.decode(code, StandardCharsets.UTF_8);
        GoogleToken googleToken = googleOAuthClient.getGoogleToken(decodedCode, origin);
        return googleOAuthClient.getUserInfo(googleToken.accessToken());
    }
}
