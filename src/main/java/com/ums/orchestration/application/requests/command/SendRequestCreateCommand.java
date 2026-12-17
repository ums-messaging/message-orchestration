package com.ums.orchestration.application.requests.command;

import com.github.f4b6a3.tsid.TsidCreator;
import com.ums.orchestration.adaptor.in.rest.requests.request.SendRequestCreateRequest;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.requests.config.SendRequestConfig;
import com.ums.orchestration.common.code.request.ChannelType;

public record SendRequestCreateCommand(
        Long sendRequestId,
        ChannelType channelType,
        Long scheduleId,
        Long uploadId,
        String customerId,
        String requestKey,
        String messageId,
        String senderKey,
        int requestRetryCount,
        int configuredRetryCount
) {
    public static SendRequestCreateCommand of(String customerId,
                                              EnumMapperValue channelType,
                                              SendRequestCreateRequest request,
                                              SendRequestConfig config) {
        return new SendRequestCreateCommand(
                TsidCreator.getTsid().toLong(),
                ChannelType.valueOf(channelType.code()),
                request.scheduleId(),
                request.uploadId(),
                customerId,
                request.customerRequestKey(),
                request.messageId(),
                request.senderKey(),
                request.retryCount(),
                config.retryCount()
        );
    }
}
