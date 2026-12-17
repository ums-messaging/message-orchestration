package com.ums.orchestration.application.schedule.factory.schedule_policy;

import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.common.code.schedule.ScheduleType;
import com.ums.orchestration.domain.schedule.policy.cycle.ScheduleCyclePolicy;
import org.springframework.stereotype.Component;

@Component
public class RealtimeScheduleFactory implements SchedulePolicyFactory {

    @Override
    public boolean supports(EnumMapperType scheduleType) {
        return scheduleType.code().equals(ScheduleType.REALTIME.code());
    }

    @Override
    public ScheduleCyclePolicy create(String cycleCd, String cycleValue) {
        return ScheduleCyclePolicy.realtimeOf();
    }
}
