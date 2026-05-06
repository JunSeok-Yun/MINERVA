package com.dumva.identityadmin.core.auth.presentation.request;

import com.dumva.identityadmin.core.auth.application.command.CandidateBatchRegisterCommand;
import com.dumva.identityadmin.core.auth.application.dto.candidate.CandidateInfo;

import java.util.List;

public record CandidateBatchRegisterRequest(
        Long examId,
        List<CandidateInfo> candidates
) {
    public CandidateBatchRegisterCommand toCommand(){
        return new CandidateBatchRegisterCommand(examId, candidates);
    }
}
