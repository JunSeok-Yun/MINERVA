package com.dumva.identityadmin.global.exception;

import com.dumva.common.response.BaseCode;
import lombok.Getter;

@Getter
public enum UserServiceErrorCode implements BaseCode {

    RSA_KEY_FILE_INVALID(500, "RSA 파일을 읽는 중 오류가 발생했습니다."),
    RSA_ALGORITHM_INVALID(500, "해결할 수 없는 암호화 알고리즘입니다."),
    COMPANY_SIGNUP_FAILED(500, "회원 가입에 실패했습니다."),
    LOGIN_FAILED(400, "로그인에 실패했습니다."),
    
    PROFILE_ALREADY_EXISTS(409, "이미 가입된 이메일 입니다."),

    CANDIDATE_ALREADY_EXISTS(409, "이미 등록된 응시자 입니다."),
    CANDIDATE_REGISTER_FAILED(500,"응시자 등록에 실패했습니다.");
    
    private final int status;
    private final String message;

    UserServiceErrorCode(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
