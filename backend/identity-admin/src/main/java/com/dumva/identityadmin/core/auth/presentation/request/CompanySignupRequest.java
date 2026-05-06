package com.dumva.identityadmin.core.auth.presentation.request;

import com.dumva.identityadmin.core.auth.application.command.CompanySignupCommand;

public record CompanySignupRequest (
        String companyName,
        String businessNumber,
        String email,
        String password
){
    public CompanySignupCommand toCommand(){
        return new CompanySignupCommand(companyName, businessNumber, email, password);
    }
}
