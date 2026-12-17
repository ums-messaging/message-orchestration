package com.ums.orchestration.domain.schedule.policy.cycle;

import com.ums.orchestration.common.code.schedule.CycleCd;
import com.ums.orchestration.common.code.schedule.ScheduleType;

public interface SchedulePolicyValue {
    ScheduleType getScheduleType();
    CycleCd getCycleCdEnum();
    String getCycleValue();
}
