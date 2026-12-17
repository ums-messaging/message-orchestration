package com.ums.orchestration.domain.common.exception.code;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ScheduleErrorCode implements DomainErrorCode {
    INVALID_RESERVATION_DATE("현재 시작에서 한시간 이후 부터 설정 가능합니다."),
    INVALID_PERIOD_FORMAT("유효하지 않은 날짜 형식입니다."),
    INVALID_PERIOD_RANGE("시작 일은 종료일 보다 이전이어야 합니다."),
    START_AT_BEFORE_NOW("시작 일은 현재보다 이전 일 수 없습니다."),
    NOT_IN_PERIOD_RESERVATION_DATE("예약 날짜는 스케쥴 기간에 포함되어야 합니다."),
    EXPIRED_SCHEDULE("[{0}] 만료된 스케쥴입니다."),
    NOT_EXECUTE_SCHEDULE("실행 가능한 스케쥴이 아닙니다."),
    RUNNING_SCHEDULE("[{0}] 실행 중인 스케쥴입니다."),
    INACTIVE_SCHEDULE("[{0}] 비활성화 된 스케쥴입니다."),
    ACTIVE_SCHEDULE("[{0}] 활성화된 스케쥴입니다. "),
    CYCLE_VALUE_NOT_MONTH("주기 값은 (월) 단위이어야 합니다."),
    ;

    private final String errorMessage;

    @Override
    public String errorMessage() {
        return this.errorMessage;
    }
}
