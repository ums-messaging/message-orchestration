package com.ums.orchestration.adaptor.in.rest.requests.response;


import com.ums.orchestration.application.requests.model.SendRequestCreateResult;

import java.time.LocalDateTime;

public record SendRequestCreateResponse(
        Long requestId,
        String channelType,
        String status,
        String customerKey,
        int retryCount,
        int partitionSize,
        LocalDateTime createdAt
) {
    public static SendRequestCreateResponse of(SendRequestCreateResult result) {
        return new SendRequestCreateResponse(
                result.requestId(),
                result.channelType().code(),
                result.status().name(),
                result.customerKey(),
                result.retryCount(),
                result.partitionSize(),
                result.createdAt()
        );
    }
}
