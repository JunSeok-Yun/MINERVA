package com.dumva.identityadmin.core.auth.application.command;

public record CompanySignupCommand(
        String companyName,
        String businessNumber,
        String email,
        String password
) {
}
