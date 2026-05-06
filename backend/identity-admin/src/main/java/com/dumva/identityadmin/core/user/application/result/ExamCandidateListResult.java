package com.dumva.identityadmin.core.user.application.result;

import com.dumva.identityadmin.core.user.domain.dto.ExamCandidateDto;
import com.dumva.identityadmin.core.user.presentation.response.ExamCandidateResponse;

import java.util.List;

public record ExamCandidateListResult(
        List<ExamCandidateDto> candidates
){
    public static ExamCandidateListResult from(List<ExamCandidateDto> candidates){
        return new ExamCandidateListResult(candidates);
    }
}
