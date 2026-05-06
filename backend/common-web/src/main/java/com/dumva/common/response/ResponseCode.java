package com.dumva.common.response;

public enum ResponseCode implements BaseCode {

    OK(200, "요청이 성공적으로 처리되었습니다."),
    CREATED(201, "리소스가 성공적으로 생성되었습니다."),
    UPDATED(200, "리소스가 성공적으로 수정되었습니다."),
    DELETED(204, "리소스가 성공적으로 삭제되었습니다.");

    private final int status;
    private final String message;

    ResponseCode(int status, String message) {
        this.status = status;
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
