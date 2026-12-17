package com.ums.orchestration.application.common.exception;

import com.ums.orchestration.application.common.exception.code.DbErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.text.MessageFormat;

@Getter
@RequiredArgsConstructor
public  class DbProcessException extends RuntimeException {
    private final DbErrorCode errorCode;
    private final Object[] args;

    public static DbProcessException of(DbErrorCode errorCode, Object... args) {
        return new DbProcessException(errorCode, args) ;
    }

    public String errorMessage() {
        return MessageFormat.format(errorCode.errorMessage(), args);
    }
}
