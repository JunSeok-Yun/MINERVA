package com.dumva.identityadmin.core.auth.application.command;

import com.dumva.identityadmin.core.auth.application.dto.candidate.CandidateInfo;

import java.util.List;

public record CandidateBatchRegisterCommand(
        Long examId,
        List<CandidateInfo> candidates
) {
}
