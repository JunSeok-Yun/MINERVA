package com.dumva.identityadmin.core.user.presentation.response;

import com.dumva.identityadmin.core.user.domain.dto.ExamCandidateDto;

public record ExamCandidateResponse(
        String name,
        String email
) {
    public static ExamCandidateResponse from(ExamCandidateDto dto){
        return new ExamCandidateResponse(
                dto.name(),
                dto.email()
        );
    }
}
