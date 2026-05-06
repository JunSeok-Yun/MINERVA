package com.dumva.identityadmin.core.auth.application.command;

public record LoginCommand(
        String code,
        String origin
) {
}
