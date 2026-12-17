package com.ums.orchestration.application.requests.async;

import com.ums.orchestration.application.upload.command.SendRequestUploadRequestCommand;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public record SendRequestUploadRequestEvent(
        Long sendRequestId,
        Long uploadId,
        String messageId,
        String senderKey,
        String channelType,
        String customerId,
        String customerKey,
        String objectKey
) {
    public static SendRequestUploadRequestEvent of(SendRequestUploadRequestCommand command) {
        SendRequest sendRequest = command.sendRequest();
        SendRequestUpload sendRequestUpload = command.sendRequestUpload();
        return new SendRequestUploadRequestEvent(
                sendRequest.getId(),
                sendRequestUpload.getId(),
                command.messageId(),
                command.senderKey(),
                sendRequest.getChannelType().name(),
                sendRequest.customerId(),
                sendRequest.customerRequestId(),
                sendRequestUpload.objectKey()
        );
    }
}
