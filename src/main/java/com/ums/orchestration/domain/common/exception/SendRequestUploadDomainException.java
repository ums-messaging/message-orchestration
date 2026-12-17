package com.ums.orchestration.domain.common.exception;

import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import com.ums.orchestration.domain.common.exception.code.DomainErrorCode;
import com.ums.orchestration.domain.common.exception.code.SendRequestUploadErrorCode;
import com.ums.orchestration.domain.upload.state.SendRequestUploadState;

public class SendRequestUploadDomainException extends DomainException {
    protected SendRequestUploadDomainException(DomainErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public static SendRequestUploadDomainException
        of(SendRequestUploadErrorCode errorCode, Object... args) {
        return new SendRequestUploadDomainException(errorCode, args);
    }
    public static SendRequestUploadDomainException transitionToState(SendRequestUploadState from, SendRequestUploadStatus to) {
        return new SendRequestUploadDomainException(
            SendRequestUploadErrorCode.COULD_NOT_CHANGE_STATE,
            from.currentStateCode().name(),
            to.name()
        );
    }
}
