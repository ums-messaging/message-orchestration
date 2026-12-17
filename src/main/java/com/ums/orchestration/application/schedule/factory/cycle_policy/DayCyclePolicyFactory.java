package com.ums.orchestration.application.schedule.factory.cycle_policy;

import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.common.exception.ScheduleBusinessException;
import com.ums.orchestration.application.common.exception.code.ScheduleErrorCode;
import com.ums.orchestration.common.code.schedule.CycleCd;
import com.ums.orchestration.domain.schedule.policy.cycle.CyclePolicyValue;
import com.ums.orchestration.domain.schedule.policy.cycle.SchedulePolicyValue;
import org.springframework.stereotype.Component;



@Component
public class DayCyclePolicyFactory implements CyclePolicy {

    @Override
    public boolean supports(EnumMapperType cycleCd) {
        return cycleCd.code().equals(CycleCd.DAY.code());
    }

    @Override
    public SchedulePolicyValue create(int day) {
        if(day < 1 || day > 31) {
            throw ScheduleBusinessException.of(ScheduleErrorCode.CYCLE_VALUE_NOT_DAY);
        }
        return CyclePolicyValue.of(CycleCd.DAY, day);
    }

}