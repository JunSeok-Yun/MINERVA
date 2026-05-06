package com.dumva.common.exception;

import com.dumva.common.response.BaseCode;

public enum ErrorCode implements BaseCode {

    INTERNAL_SERVER_ERROR(500, "서버 내부 오류가 발생했습니다."),
    INVALID_REQUEST(400, "잘못된 요청입니다."),
    USER_CONTEXT_UNAVAILABLE(401, "user context 정보가 없습니다.");

    private final int status;
    private final String message;

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    ErrorCode(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
