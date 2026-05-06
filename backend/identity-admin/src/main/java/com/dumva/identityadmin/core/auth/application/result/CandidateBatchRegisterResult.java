package com.dumva.identityadmin.core.auth.application.result;

import com.dumva.identityadmin.core.auth.application.dto.candidate.FailedCandidateInfo;

import java.util.List;

public record CandidateBatchRegisterResult(
        int successCount,
        int failCount,
        List<FailedCandidateInfo> failures
) {}
