package com.dumva.common.handler;

import com.dumva.common.exception.DumvaException;
import com.dumva.common.exception.ErrorCode;
import com.dumva.common.response.ApiResponse;
import com.dumva.common.response.BaseCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DumvaException.class)
    public ResponseEntity<ApiResponse<ErrorCode>> handleDumvaException(DumvaException e){
        BaseCode errorCode = e.getBaseCode();
        ApiResponse<ErrorCode> body = ApiResponse.error(errorCode);
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(body);
    }

}
