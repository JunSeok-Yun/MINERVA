package com.dumva.identityadmin.core.auth.application.command;

public record CandidateRegisterCommand(
        Long examId,
        String email,
        String name,
        String candidateNo,
        String password
) {
}
