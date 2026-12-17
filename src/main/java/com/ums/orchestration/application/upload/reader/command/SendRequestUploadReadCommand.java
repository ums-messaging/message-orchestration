package com.ums.orchestration.application.upload.reader.command;


import com.ums.orchestration.application.requests.async.SendRequestUploadRequestEvent;
import com.ums.orchestration.application.upload.config.SendRequestUploadConfig;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.customer.CustomerRequestKey;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public record SendRequestUploadReadCommand(
        Long sendRequestId,
        Long uploadId,
        String customerId,
        String customerKey,
        String objectKey,
        int batchSize
) {
    public static SendRequestUploadReadCommand of(SendRequestUploadRequestEvent event, SendRequestUploadConfig config) {
        return new SendRequestUploadReadCommand(
                event.sendRequestId(),
                event.uploadId(),
                event.customerId(),
                event.customerKey(),
                event.objectKey(),
                config.batchSize()
        );
    }
}
