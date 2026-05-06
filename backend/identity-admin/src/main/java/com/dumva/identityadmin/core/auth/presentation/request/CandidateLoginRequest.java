package com.dumva.identityadmin.core.auth.presentation.request;

import com.dumva.identityadmin.core.auth.application.command.CandidateLoginCommand;

public record CandidateLoginRequest(
        String candidateNo,
        String password
) {
    public CandidateLoginCommand toCommand(){
        return new CandidateLoginCommand(candidateNo, password);
    }
}
