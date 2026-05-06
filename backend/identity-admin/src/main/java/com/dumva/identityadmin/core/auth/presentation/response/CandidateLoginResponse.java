package com.dumva.identityadmin.core.auth.presentation.response;

import com.dumva.identityadmin.core.auth.application.result.CandidateLoginResult;

public record CandidateLoginResponse(
        Long examId,
        String name,
        String accessToken,
        String refreshToken,
        String role
) {
    public static CandidateLoginResponse from(CandidateLoginResult result){
        return new CandidateLoginResponse(
                    result.examId(),
                    result.name(),
                    result.accessToken(),
                    result.refreshToken(),
                    result.role()
                );
    }
}
