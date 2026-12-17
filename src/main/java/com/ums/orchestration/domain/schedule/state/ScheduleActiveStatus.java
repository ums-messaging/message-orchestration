package com.ums.orchestration.domain.schedule.state;

import com.ums.orchestration.common.code.schedule.ScheduleEventCode;
import com.ums.orchestration.common.code.schedule.ScheduleState;
import com.ums.orchestration.domain.common.status.StatusStateEvent;
import com.ums.orchestration.domain.common.exception.ScheduleDomainException;
import com.ums.orchestration.domain.common.exception.code.ScheduleErrorCode;

public class ScheduleActiveStatus implements ScheduleStatus {

    @Override
    public ScheduleStatus onEvent(StatusStateEvent event) {
        ScheduleEventCode eventCode = ScheduleEventCode.valueOf(event.eventCode());
        switch (eventCode) {
            case TO_ACTIVE -> {
                throw ScheduleDomainException.of(
                        ScheduleErrorCode.ACTIVE_SCHEDULE
                );
            }
            case TO_RUNNING -> {
                return new ScheduleRunningStatus();
            }
            case TO_INACTIVE -> {
                return new ScheduleInActiveStatus();
            }
        }
        return null;
    }

    @Override
    public ScheduleState getCurrentCode() {
        return ScheduleState.ACTIVE;
    }
}
