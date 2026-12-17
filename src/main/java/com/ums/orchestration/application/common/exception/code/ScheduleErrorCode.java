package com.ums.orchestration.application.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ScheduleErrorCode implements BusinessErrorCode {
    INVALID_CYCLE_VALUE("주기 값은 숫자 형태이어야 합니다."),
    CYCLE_VALUE_NOT_DAY("주기 값은 (일) 단위이어야 합니다."),
    CYCLE_VALUE_NOT_HOUR("주기 값은 (시간) 단위이어야 합니다."),
    CYCLE_VALUE_NOT_MONTH("주기 값은 (월) 단위이어야 합니다."),
    CYCLE_VALUE_NOT_MINUTE("주기 값은 (분) 단위이어야 합니다."),
    ;

    private final String errorMessage;

    @Override
    public String errorMessage() {
        return errorMessage;
    }
}
