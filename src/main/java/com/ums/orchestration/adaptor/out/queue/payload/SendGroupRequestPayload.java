package com.ums.orchestration.adaptor.out.queue.payload;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;

import java.util.List;

public record SendGroupRequestPayload(
   Long sendRequestId,
   String customerId,
   String customerKey,
   @JsonUnwrapped
   DomainGroup group,
   List<SendTargetRequestPayload> targetList
) {
    public static SendGroupRequestPayload of(SendRequest sendRequest, DomainGroup group, List<SendTargetRequest> targetList) {
        List<SendTargetRequestPayload> payloads = targetList.stream().map(SendTargetRequestPayload::of)
                .toList();
        return new SendGroupRequestPayload(
                sendRequest.getId(),
                sendRequest.customerId(),
                sendRequest.customerRequestId(),
                group,
                payloads
        );
    }
}
