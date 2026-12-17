package com.ums.orchestration.common.code.schedule;


import com.ums.orchestration.application.common.mapper.EnumMapper;
import com.ums.orchestration.application.common.mapper.EnumMapperType;

public enum ScheduleCode implements EnumMapper {
    CYCLE_CD(CycleCd.class),
    SCHEDULE_TYPE(ScheduleType.class),
//    SCHEDULE_STATUS(ScheduleState.class),
//    SCHEDULE_EVENT(ScheduleEventCode.class),
    ;

    Class<? extends EnumMapperType> code;

    ScheduleCode(Class<? extends EnumMapperType> code) {
        this.code = code;
    }

    @Override
    public String key() {
        return name();
    }

    @Override
    public Class<? extends EnumMapperType> code() {
        return this.code;
    }
}
