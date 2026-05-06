package com.dumva.identityadmin.core.user.presentation.response;

import com.dumva.identityadmin.core.user.application.result.ExamCandidateListResult;
import com.dumva.identityadmin.core.user.domain.dto.ExamCandidateDto;

import java.util.List;

public record ExamCandidateListResponse(
        List<ExamCandidateResponse> candidates
) {
    public static ExamCandidateListResponse from (ExamCandidateListResult result){
        return new ExamCandidateListResponse(
                result.candidates().stream()
                        .map(ExamCandidateResponse::from)
                        .toList()
        );
    }
}
