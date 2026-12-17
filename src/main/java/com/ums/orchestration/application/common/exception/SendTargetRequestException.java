package com.ums.orchestration.application.common.exception;


import com.ums.orchestration.application.common.exception.code.BusinessErrorCode;
import com.ums.orchestration.application.common.exception.code.SendTargetRequestErrorCode;

public class SendTargetRequestException extends BusinessException {
    protected SendTargetRequestException(BusinessErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public static SendTargetRequestException of(SendTargetRequestErrorCode errorCode, Object... args) {
        return new SendTargetRequestException(errorCode, args);
    }
}
