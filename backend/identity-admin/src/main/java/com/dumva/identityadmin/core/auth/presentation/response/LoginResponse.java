package com.dumva.identityadmin.core.auth.presentation.response;

import com.dumva.identityadmin.core.auth.application.result.LoginResult;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String username,
        String nickname,
        String role,
        String email
) {
    public static LoginResponse from(LoginResult result) {
        return new LoginResponse(
                result.accessToken(),
                result.refreshToken(),
                result.username(),
                result.nickname(),
                result.role(),
                result.email());
    }
}
