package com.ums.orchestration.domain.schedule.state;

import com.ums.orchestration.common.code.schedule.ScheduleState;
import com.ums.orchestration.domain.common.status.StatusState;
import com.ums.orchestration.domain.common.status.StatusStateEvent;

public interface ScheduleStatus extends StatusState {
    ScheduleStatus onEvent(StatusStateEvent event);
    ScheduleState getCurrentCode();
    default boolean isRunning() {
        return getCurrentCode() == ScheduleState.RUNNING;
    }

    default boolean isInActive() {
        return getCurrentCode() == ScheduleState.INACTIVE;
    }

    default boolean isActive() {
        return getCurrentCode() == ScheduleState.ACTIVE;
    }
}
