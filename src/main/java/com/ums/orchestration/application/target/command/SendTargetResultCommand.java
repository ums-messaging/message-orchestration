package com.ums.orchestration.application.target.command;

import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetResultPayload;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;

public record SendTargetResultCommand(
        Long groupId,
        String contact,
        SendTargetRequestStatusCode status,
        String resultCode,
        String resultMessage
) {
    public static SendTargetResultCommand of(SendTargetRequestStatusCode status, SendTargetResultPayload payload) {
        return new SendTargetResultCommand(
                payload.groupId(),
                payload.contact(),
                status,
                payload.resultCode(),
                payload.resultMessage()
        );
    }
}
