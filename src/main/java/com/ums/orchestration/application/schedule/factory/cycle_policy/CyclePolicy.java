package com.ums.orchestration.application.schedule.factory.cycle_policy;


import com.ums.orchestration.application.common.mapper.EnumMapperSelector;
import com.ums.orchestration.application.common.exception.ScheduleBusinessException;
import com.ums.orchestration.application.common.exception.code.ScheduleErrorCode;
import com.ums.orchestration.domain.schedule.policy.cycle.SchedulePolicyValue;

public interface CyclePolicy extends EnumMapperSelector {
    SchedulePolicyValue create(int cycleValue);
    default SchedulePolicyValue create(String cycleValue) {
        try {
            int cycle = Integer.parseInt(cycleValue);
            return create(cycle);
        } catch (NumberFormatException e) {
            throw ScheduleBusinessException.of(ScheduleErrorCode.INVALID_CYCLE_VALUE);
        }
    }
}
