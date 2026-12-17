package com.ums.orchestration.domain.common.exception;

import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.common.exception.code.SendRequestErrorCode;
import com.ums.orchestration.domain.request.state.SendRequestState;

public class SendRequestDomainException extends DomainException {
    protected SendRequestDomainException(SendRequestErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public static SendRequestDomainException of(SendRequestErrorCode errorCode, Object... args) {
        return new SendRequestDomainException(errorCode);
    }
    public static SendRequestDomainException of(SendRequestState from, SendRequestStatus to) {
        return new SendRequestDomainException(SendRequestErrorCode.NOT_CHANGE_STATUS, from.currentStatus().name(),
                    to.name()
                );
    }
}
