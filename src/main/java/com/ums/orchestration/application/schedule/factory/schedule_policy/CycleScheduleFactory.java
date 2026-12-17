package com.ums.orchestration.application.schedule.factory.schedule_policy;

import com.ums.orchestration.application.common.mapper.EnumMapperFactory;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.schedule.factory.cycle_policy.CyclePolicy;
import com.ums.orchestration.common.code.schedule.CycleCd;
import com.ums.orchestration.common.code.schedule.ScheduleCode;
import com.ums.orchestration.common.code.schedule.ScheduleType;
import com.ums.orchestration.domain.schedule.policy.cycle.ScheduleCyclePolicy;
import com.ums.orchestration.domain.schedule.policy.cycle.SchedulePolicyValue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CycleScheduleFactory implements SchedulePolicyFactory {
    private final EnumMapperFactory factory;
    private final List<CyclePolicy> policyList;

    @Override
    public boolean supports(EnumMapperType scheduleType) {
        return scheduleType.code().equals(ScheduleType.CYCLE.code());
    }

    @Override
    public ScheduleCyclePolicy create(String cycleCd, String cycleValue) {
        EnumMapperValue enumMapperValue = factory.findEnumMapperValue(ScheduleCode.CYCLE_CD, cycleCd);
        CyclePolicy cyclePolicy = policyList.stream()
                .filter(policy -> policy.supports(CycleCd.valueOf(enumMapperValue.code())))
                .findFirst()
                .orElseThrow();
        SchedulePolicyValue value = cyclePolicy.create(cycleValue);

        return ScheduleCyclePolicy.of(value);
    }
}
