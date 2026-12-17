package com.ums.orchestration.application.channel;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EmailResponseBody(
        Long requestId,
        String groupKey,
        int partitionSize
) {
}
