package com.ums.orchestration.application.upload.command;

import com.ums.orchestration.application.requests.command.SendRequestCreateCommand;
import com.ums.orchestration.application.requests.result.SendRequestContext;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.schedule.Schedule;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public record SendRequestUploadRequestCommand(
        Schedule schedule,
        SendRequest sendRequest,
        SendRequestUpload sendRequestUpload,
        String messageId,
        String senderKey
) {
    public static SendRequestUploadRequestCommand of(SendRequestCreateCommand command, SendRequestContext context) {
        return new SendRequestUploadRequestCommand(context.schedule(),
                context.sendRequest(), context.sendRequestUpload(), command.messageId(), command.senderKey());
    }
}
