package com.dumva.identityadmin.core.auth.application.dto.candidate;

public record FailedCandidateInfo(
        int index,
        String email,
        String reason
) {}
