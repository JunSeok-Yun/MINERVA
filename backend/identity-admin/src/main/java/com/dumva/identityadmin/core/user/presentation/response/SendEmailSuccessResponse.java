package com.dumva.identityadmin.core.user.presentation.response;

public record SendEmailSuccessResponse(String message) {
    public static SendEmailSuccessResponse ok() {
        return new SendEmailSuccessResponse("Emails sent successfully");
    }
}
