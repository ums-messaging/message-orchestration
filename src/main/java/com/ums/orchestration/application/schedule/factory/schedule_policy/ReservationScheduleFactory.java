package com.ums.orchestration.application.schedule.factory.schedule_policy;


import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.common.code.schedule.ScheduleType;
import com.ums.orchestration.domain.schedule.policy.cycle.ReservationPolicyValue;
import com.ums.orchestration.domain.schedule.policy.cycle.ScheduleCyclePolicy;
import com.ums.orchestration.domain.schedule.policy.cycle.SchedulePolicyValue;
import org.springframework.stereotype.Component;

@Component
public class ReservationScheduleFactory implements SchedulePolicyFactory {
    @Override
    public boolean supports(EnumMapperType scheduleType) {
        return scheduleType.code().equals(ScheduleType.RESERVATION.code());
    }

    @Override
    public ScheduleCyclePolicy create(String cycleCd, String cycleValue) {
        SchedulePolicyValue value = ReservationPolicyValue.of(cycleValue);
        return ScheduleCyclePolicy.of(value);
    }
}
