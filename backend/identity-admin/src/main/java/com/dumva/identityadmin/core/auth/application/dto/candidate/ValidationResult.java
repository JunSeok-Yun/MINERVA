package com.dumva.identityadmin.core.auth.application.dto.candidate;

import com.dumva.identityadmin.core.auth.application.command.CandidateRegisterCommand;

import java.util.List;

public record ValidationResult(
        List<FailedCandidateInfo> failures,
        List<CandidateRegisterCommand> validCandidates
) {
}
