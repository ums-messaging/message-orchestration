package com.ums.orchestration.application.common.exception;


import com.ums.orchestration.application.common.mapper.EnumMapper;
import com.ums.orchestration.application.common.exception.code.EnumMapperErrorCode;

public class EnumMapperException extends BusinessException {
    protected EnumMapperException(EnumMapperErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }


    public static EnumMapperException of(EnumMapper key, String value) {
        return new EnumMapperException(EnumMapperErrorCode.INVALID_CODE, key.code(), value);
    }

    public static EnumMapperException of(EnumMapper key) {
        return new EnumMapperException(EnumMapperErrorCode.INVALID_CODE, key.code());
    }
}
