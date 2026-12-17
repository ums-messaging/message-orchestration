package com.ums.orchestration.application.common.exception;

import com.ums.orchestration.application.common.exception.code.SendRequestUploadErrorCode;

public class SendRequestUploadBusinessException extends BusinessException {
    private SendRequestUploadBusinessException(SendRequestUploadErrorCode errorCode, Object[] args) {
        super(errorCode, args);
    }

    public static SendRequestUploadBusinessException of(SendRequestUploadErrorCode errorCode, Object... args) {
        return new SendRequestUploadBusinessException(errorCode, args);
    }

}
