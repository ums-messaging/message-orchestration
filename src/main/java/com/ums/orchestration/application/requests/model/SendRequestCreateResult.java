package com.ums.orchestration.application.requests.model;

import com.ums.orchestration.common.code.request.ChannelType;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.common.code.schedule.CycleCd;
import com.ums.orchestration.common.code.schedule.ScheduleType;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.schedule.Schedule;

import java.time.LocalDateTime;

public record SendRequestCreateResult(
        Long requestId,
        String customerId,
        String customerKey,
        String messageId,
        ChannelType channelType,
        ScheduleType scheduleType,
        SendRequestStatus status,
        CycleCd cycleCd,
        String cycleValue,
        int retryCount,
        int partitionSize,
        LocalDateTime createdAt

) {
    public static SendRequestCreateResult of(String messageId, SendRequest sendRequest) {
        return new SendRequestCreateResult(
                sendRequest.getId(),
                sendRequest.customerId(),
                sendRequest.customerRequestId(),
                messageId,
                sendRequest.getChannelType(),
                null,
                sendRequest.getState().currentStatus(),
                null,
                null,
                sendRequest.getRetryCount(),
                sendRequest.getPartitionSize(),
                sendRequest.getCreatedAt()
        );
    }
}
