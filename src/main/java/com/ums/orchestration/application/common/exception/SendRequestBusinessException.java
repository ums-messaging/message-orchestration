package com.ums.orchestration.application.common.exception;

import com.ums.orchestration.application.common.exception.code.BusinessErrorCode;
import com.ums.orchestration.application.common.exception.code.SendRequestErrorCode;

public class SendRequestBusinessException extends BusinessException {
    protected SendRequestBusinessException(BusinessErrorCode errorCode, Object[] args) {
        super(errorCode, args);
    }

    public static SendRequestBusinessException of(SendRequestErrorCode errorCode, Object... args) {
        return new SendRequestBusinessException(errorCode, args);
    }
}
