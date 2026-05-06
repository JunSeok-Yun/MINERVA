package com.dumva.identityadmin.core.auth.application.command;

public record CandidateLoginCommand(
        String candidateNo,
        String password
) {
}
