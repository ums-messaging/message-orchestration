package com.ums.orchestration.adaptor.out.api.message.response;

public record ChannelResponse<T>(
        String code,
        String status,
        String message,
        T details
) {
}
