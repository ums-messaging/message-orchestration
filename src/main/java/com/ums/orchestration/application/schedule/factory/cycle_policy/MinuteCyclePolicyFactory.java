package com.ums.orchestration.application.schedule.factory.cycle_policy;

import com.ums.orchestration.application.common.exception.ScheduleBusinessException;
import com.ums.orchestration.application.common.exception.code.ScheduleErrorCode;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.common.code.schedule.CycleCd;
import com.ums.orchestration.domain.schedule.policy.cycle.CyclePolicyValue;
import org.springframework.stereotype.Component;



@Component
public class MinuteCyclePolicyFactory implements CyclePolicy {

    @Override
    public boolean supports(EnumMapperType cycleCd) {
        return cycleCd.code().equals(CycleCd.MINUTE.code());
    }

    @Override
    public CyclePolicyValue create(int minute) {
        if(minute < 0 || minute > 59) {
            throw ScheduleBusinessException.of(ScheduleErrorCode.CYCLE_VALUE_NOT_MINUTE);

        }
        return CyclePolicyValue.of(CycleCd.MINUTE, minute);
    }
}
