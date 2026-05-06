package com.dumva.message.core.email.infrastructure.dto;

public record CandidateDto(
        String name,
        String email,
        String candidateNo,
        String password
) {
}
