package com.ums.orchestration.adaptor.in.queue.paylod;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SendTargetResultPayload(
        Long sendRequestId,
        Long groupId,
        String groupKey,
        String contact,
        Integer retryCount,
        String resultCode,
        String resultMessage
) {
}
