package com.dumva.common.response;


public class ApiResponse<T> {
    private int status;
    private String message;
    private T data;

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.of(ResponseCode.OK, data);
    }

    public static <T> ApiResponse<T> error(BaseCode code) {
        return new ApiResponse<>(code.getStatus(), code.getMessage(), null);
    }

    public static <T> ApiResponse<T> of(BaseCode code, T data) {
        return new ApiResponse<>(code.getStatus(), code.getMessage(), data);
    }

    public static <T> ApiResponse<T> of(BaseCode code) {
        return new ApiResponse<>(code.getStatus(), code.getMessage(), null);
    }

    public ApiResponse(int status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}
