package com.dumva.identityadmin.core.auth.presentation.response;

import com.dumva.identityadmin.core.auth.application.dto.candidate.FailedCandidateInfo;
import com.dumva.identityadmin.core.auth.application.result.CandidateBatchRegisterResult;

import java.util.List;

public record CandidateBatchRegisterResponse(
        int successCount,
        int failCount,
        List<FailedCandidateInfo> failures
) {
    public static CandidateBatchRegisterResponse from(CandidateBatchRegisterResult result){
        return new CandidateBatchRegisterResponse(result.successCount(), result.failCount(), result.failures());
    }
}
