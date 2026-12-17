package com.ums.orchestration.domain.schedule.state;

import com.ums.orchestration.common.code.schedule.ScheduleEventCode;
import com.ums.orchestration.common.code.schedule.ScheduleState;
import com.ums.orchestration.domain.common.status.StatusStateEvent;
import com.ums.orchestration.domain.common.exception.ScheduleDomainException;
import com.ums.orchestration.domain.common.exception.code.ScheduleErrorCode;

public class ScheduleInActiveStatus implements ScheduleStatus {

    @Override
    public ScheduleStatus onEvent(StatusStateEvent event) {
        ScheduleEventCode eventCode = ScheduleEventCode.valueOf(event.eventCode());
        switch (eventCode) {
            case TO_ACTIVE -> {
                return new ScheduleActiveStatus();
            }
            case TO_RUNNING -> {
                throw ScheduleDomainException.of(ScheduleErrorCode.RUNNING_SCHEDULE);
            }
            case TO_INACTIVE -> {
                throw ScheduleDomainException.of(ScheduleErrorCode.INACTIVE_SCHEDULE);
            }
        }
        return null;
    }

    @Override
    public ScheduleState getCurrentCode() {
        return ScheduleState.INACTIVE;
    }
}
