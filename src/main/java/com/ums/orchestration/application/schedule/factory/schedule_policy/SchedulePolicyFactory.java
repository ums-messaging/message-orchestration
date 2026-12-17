package com.ums.orchestration.application.schedule.factory.schedule_policy;

import com.ums.orchestration.application.common.mapper.EnumMapperSelector;
import com.ums.orchestration.domain.schedule.policy.cycle.ScheduleCyclePolicy;

public interface SchedulePolicyFactory extends EnumMapperSelector {
   ScheduleCyclePolicy create(String cycleCd, String cycleValue);
}
