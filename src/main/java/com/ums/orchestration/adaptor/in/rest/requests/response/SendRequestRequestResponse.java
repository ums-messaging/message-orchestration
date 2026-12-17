package com.ums.orchestration.adaptor.in.rest.requests.response;

import com.ums.orchestration.domain.request.SendRequest;

public record SendRequestRequestResponse(
        Long sendRequestId,
        String status
) {
    public static SendRequestRequestResponse of(SendRequest sendRequest) {
        return new SendRequestRequestResponse(
                sendRequest.getId(),
                sendRequest.getState().currentStatus().name()
        );
    }
}
