package com.dumva.identityadmin.core.user.infrastructure.event;

public record CandidatePayload(
        String name,
        String email,
        String candidateNo,
        String password
) {
}
