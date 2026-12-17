package com.ums.orchestration.domain.common.exception;

import com.ums.orchestration.domain.common.exception.code.ScheduleErrorCode;

public class ScheduleDomainException extends DomainException {
    private ScheduleDomainException(ScheduleErrorCode errorCode, Object[] args) {
        super(errorCode, args);
    }

    public static ScheduleDomainException of(ScheduleErrorCode errorCode, Object... args) {
        return new ScheduleDomainException(errorCode, args);
    }
}
