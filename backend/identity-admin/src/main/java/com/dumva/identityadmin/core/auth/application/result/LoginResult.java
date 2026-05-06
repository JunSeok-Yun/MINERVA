package com.dumva.identityadmin.core.auth.application.result;

import com.dumva.identityadmin.core.user.domain.dto.CompanyUserDto;
import com.dumva.identityadmin.core.user.domain.dto.UserDto;

public record LoginResult(
        String accessToken,
        String refreshToken,
        String username,
        String nickname,
        String role,
        String email
) {
    public static LoginResult from(String accessToken, String refreshToken, UserDto user) {
        return new LoginResult(
                accessToken,
                refreshToken,
                user.name(),
                user.email(),
                user.role().name(),
                user.email());
    }

    public static LoginResult from(String accessToken, String refreshToken, CompanyUserDto user) {
        return new LoginResult(
                accessToken,
                refreshToken,
                user.name(),
                user.email(),
                user.role().name(),
                user.email());
    }
}
