package com.ums.orchestration.common.code.schedule;


import com.ums.orchestration.domain.common.status.StatusFactory;
import com.ums.orchestration.domain.common.status.StatusStateEvent;

public enum ScheduleEventCode implements StatusStateEvent {
    TO_ACTIVE(ScheduleState.ACTIVE, "활성화"),
    TO_INACTIVE(ScheduleState.INACTIVE, "비활성화"),
    TO_RUNNING(ScheduleState.RUNNING, "실행중");

    ScheduleState state;
    String description;

    ScheduleEventCode(ScheduleState state, String description) {
        this.state = state;
        this.description = description;
    }


    @Override
    public StatusFactory transferToState() {
        return null;
    }

    @Override
    public String eventCode() {
        return null;
    }
}
