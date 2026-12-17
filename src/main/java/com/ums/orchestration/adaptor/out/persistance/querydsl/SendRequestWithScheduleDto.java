package com.ums.orchestration.adaptor.out.persistance.querydsl;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.ScheduleEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestEntity;

public record SendRequestWithScheduleDto(
        ScheduleEntity schedule,
        SendRequestEntity sendRequest
) {
}
