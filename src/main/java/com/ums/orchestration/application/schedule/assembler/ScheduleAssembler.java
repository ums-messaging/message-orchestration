package com.ums.orchestration.application.schedule.assembler;

import com.ums.orchestration.adaptor.in.rest.schedule.request.ScheduleCreateRequest;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.ScheduleEntity;
import com.ums.orchestration.application.common.mapper.EnumMapperFactory;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.schedule.factory.schedule_policy.SchedulePolicyFactory;
import com.ums.orchestration.common.code.schedule.ScheduleCode;
import com.ums.orchestration.common.code.schedule.ScheduleType;
import com.ums.orchestration.domain.schedule.policy.cycle.ScheduleCyclePolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;


@Component
@RequiredArgsConstructor
public class ScheduleAssembler {
    private final EnumMapperFactory enumMapperFactory;
    private final List<SchedulePolicyFactory> schedulePolicyFactories;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd HH:mm");

    public ScheduleEntity createSchedule(ScheduleCreateRequest command) {
        EnumMapperValue scheduleType = enumMapperFactory.findEnumMapperValue(ScheduleCode.SCHEDULE_TYPE, command.scheduleType());
        ScheduleType scheduleTypeCode = ScheduleType.valueOf(scheduleType.code());
        ScheduleCyclePolicy cyclePolicy = resolveCyclePolicy(command, scheduleTypeCode);
        return null;
    }

    private ScheduleCyclePolicy resolveCyclePolicy(ScheduleCreateRequest command, ScheduleType scheduleType) {
        return schedulePolicyFactories.stream()
                .filter(factory -> factory.supports(scheduleType))
                .map(factory -> factory.create(command.cycleCd(), command.cycleValue()))
                .findFirst()
                .orElseThrow();
    }

}
