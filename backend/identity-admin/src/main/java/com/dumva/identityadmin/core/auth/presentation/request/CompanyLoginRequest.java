package com.dumva.identityadmin.core.auth.presentation.request;

import com.dumva.identityadmin.core.auth.application.command.CompanyLoginCommand;

public record CompanyLoginRequest(
        String email,
        String password
) {
    public CompanyLoginCommand toCommend(){
        return new CompanyLoginCommand(this.email(), this.password());
    }
}
