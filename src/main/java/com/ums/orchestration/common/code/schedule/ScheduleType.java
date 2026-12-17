package com.ums.orchestration.common.code.schedule;


import com.ums.orchestration.application.common.mapper.EnumMapperType;

public enum ScheduleType implements EnumMapperType {
    REALTIME("RT", "실시간"),
    RESERVATION("RV", "예약"),
    CYCLE("CL", "주기");

    String value;
    String description;

    ScheduleType(String value, String description) {
        this.value = value;
        this.description = description;
    }

    @Override
    public String code() {
        return this.name();
    }

    @Override
    public String value() {
        return this.value;
    }

    @Override
    public String description() {
        return this.description;
    }
}
