package com.ums.orchestration.adaptor.in.rest.requests.request;

import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.requests.command.SendRequestCreateCommand;
import com.ums.orchestration.application.requests.config.SendRequestConfig;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SendRequestCreateRequest(
        @NotNull(message = "SEND_REQUEST:SCHEDULE_REQUIRED")
        Long scheduleId,
        String channel,
        @NotBlank(message = "SEND_REQUEST:CUSTOMER_KEY_REQUIRED")
        String customerRequestKey,
        Long uploadId,
        @NotBlank(message = "SEND_REQUEST:TEMPLATE_KEY_REQUIRED")
        String messageId,
        int retryCount,
        String senderKey
) {
        public SendRequestCreateCommand toCommand(EnumMapperValue channelType,
                                                  String customerId,
                                                  SendRequestConfig config) {
                return SendRequestCreateCommand.of(
                        customerId,
                        channelType,
                        this,
                        config
                );
        }
}
