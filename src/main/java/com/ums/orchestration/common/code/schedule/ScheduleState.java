package com.ums.orchestration.common.code.schedule;

import com.ums.orchestration.domain.common.status.StatusFactory;
import com.ums.orchestration.domain.schedule.state.ScheduleActiveStatus;
import com.ums.orchestration.domain.schedule.state.ScheduleInActiveStatus;
import com.ums.orchestration.domain.schedule.state.ScheduleRunningStatus;
import com.ums.orchestration.domain.schedule.state.ScheduleStatus;

public enum ScheduleState implements StatusFactory {
    RUNNING("RUNNING","실행중") {
        @Override
        public ScheduleStatus createStatus() {
            return new ScheduleRunningStatus();
        }
    },
    ACTIVE("ACTIVE", "활성화") {
        @Override
        public ScheduleStatus createStatus() {
            return new ScheduleActiveStatus();
        }
    },
    INACTIVE("INACTIVE", "비활성화") {
        @Override
        public ScheduleStatus createStatus() {
            return new ScheduleInActiveStatus();
        }
    };

    String value;
    String description;

    ScheduleState(String value, String description) {
        this.value = value;
        this.description = description;
    }
    @Override
    public ScheduleStatus createStatus() {
        return createStatus();
    }
}