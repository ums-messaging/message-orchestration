package com.ums.orchestration.adaptor.out.api.message.response;

public record EmailMessageResponse(
        String code,
        String status,
        String message,
        String details
) {
}
