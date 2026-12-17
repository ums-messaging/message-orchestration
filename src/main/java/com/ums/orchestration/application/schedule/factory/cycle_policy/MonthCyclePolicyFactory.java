package com.ums.orchestration.application.schedule.factory.cycle_policy;

import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.domain.common.exception.ScheduleDomainException;
import com.ums.orchestration.domain.common.exception.code.ScheduleErrorCode;
import com.ums.orchestration.domain.schedule.policy.cycle.CyclePolicyValue;
import org.springframework.stereotype.Component;

import static com.ums.orchestration.common.code.schedule.CycleCd.MONTH;


@Component
public class MonthCyclePolicyFactory implements CyclePolicy {

    @Override
    public boolean supports(EnumMapperType cycleCd) {
        return cycleCd.code().equals(MONTH.code());
    }

    @Override
    public CyclePolicyValue create(int month) {
        if(month < 1 || month > 12) {
            throw ScheduleDomainException.of(ScheduleErrorCode.CYCLE_VALUE_NOT_MONTH);
        }
        return CyclePolicyValue.of(MONTH, month);
    }
}
