package com.dumva.identityadmin.core.auth.application.result;

public record CompanySignupResult(
        String message
) {
    public static CompanySignupResult success() {
        return new CompanySignupResult("회원 가입을 성공했습니다.");
    }
}
