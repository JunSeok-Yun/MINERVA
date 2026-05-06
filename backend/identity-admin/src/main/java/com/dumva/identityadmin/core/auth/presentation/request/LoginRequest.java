package com.dumva.identityadmin.core.auth.presentation.request;

import com.dumva.identityadmin.core.auth.application.command.LoginCommand;

public record LoginRequest(
        String code
) {
    public LoginCommand toCommandWithOrigin(String origin) {
        return new LoginCommand(code, origin);
    }
}
