package com.dumva.common.exception;

import com.dumva.common.response.BaseCode;

public class DumvaException extends RuntimeException{
    private final BaseCode baseCode;

    public BaseCode getBaseCode() {
        return baseCode;
    }

    public DumvaException(BaseCode baseCode){
        super(baseCode.getMessage());
        this.baseCode = baseCode;
    }

    public DumvaException(BaseCode baseCode, String message){
        super(message);
        this.baseCode = baseCode;
    }
}
