package com.dumva.identityadmin.core.auth.presentation.response;

import com.dumva.identityadmin.core.auth.application.result.CompanySignupResult;

public record CompanySignupResponse(
        String message
) {
    public static CompanySignupResponse from(CompanySignupResult result){
        return new CompanySignupResponse(result.message());
    }
}
