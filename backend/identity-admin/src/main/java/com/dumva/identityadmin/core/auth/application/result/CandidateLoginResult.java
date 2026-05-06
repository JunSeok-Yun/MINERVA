package com.dumva.identityadmin.core.auth.application.result;

import com.dumva.identityadmin.core.user.domain.dto.CandidateUserDto;

public record CandidateLoginResult(
    Long examId,
    String name,
    String accessToken,
    String refreshToken,
    String role
){
    public static CandidateLoginResult from(String accessToken, String refreshToken,CandidateUserDto user){
        return new CandidateLoginResult(
                user.examId(),
                user.name(),
                accessToken,
                refreshToken,
                user.role().name()
        );
    }
}
