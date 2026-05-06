package com.dumva.identityadmin.core.auth.application.command;

public record CompanyLoginCommand(
        String email,
        String password
) {
}
