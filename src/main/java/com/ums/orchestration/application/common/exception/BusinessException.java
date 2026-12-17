package com.ums.orchestration.application.common.exception;

import com.ums.orchestration.application.common.exception.code.BusinessErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.text.MessageFormat;

@Getter
@RequiredArgsConstructor
public abstract class BusinessException extends RuntimeException {
    private final Object id;
    private final BusinessErrorCode errorCode;
    private final Object[] args;

    protected BusinessException(BusinessErrorCode errorCode, Object... args) {
        this.id = null;
        this.errorCode = errorCode;
        this.args = args;
    }

    public String getErrorMessage() {
        String errorMessage = MessageFormat.format(errorCode.errorMessage(), args);
        if(errorMessage.length() > 1000) {
            return errorMessage.substring(0, 999);
        }
        return errorMessage;
    }
}
