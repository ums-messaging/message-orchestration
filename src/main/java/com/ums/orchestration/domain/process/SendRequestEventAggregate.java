package com.ums.orchestration.domain.process;

import com.ums.orchestration.common.code.process.SendRequestProcessEventType;

public record SendRequestEventAggregate(
        SendRequestProcessEventType eventType,
        Long aggregateId,
        String aggregateName
) {
}
