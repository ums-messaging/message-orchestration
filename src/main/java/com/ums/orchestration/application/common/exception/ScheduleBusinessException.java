package com.ums.orchestration.application.common.exception;


import com.ums.orchestration.application.common.exception.code.ScheduleErrorCode;

public class ScheduleBusinessException extends BusinessException {
    private ScheduleBusinessException(ScheduleErrorCode errorCode, Object[] args) {
        super(errorCode, args);
    }

    public static ScheduleBusinessException of(ScheduleErrorCode errorCode, Object... args) {
        return new ScheduleBusinessException(errorCode, args);
    }
}
