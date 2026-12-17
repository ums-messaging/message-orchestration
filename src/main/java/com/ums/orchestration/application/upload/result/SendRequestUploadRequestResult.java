package com.ums.orchestration.application.upload.result;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public record SendRequestUploadRequestResult(
        Long id,
        SendRequestUploadEventType eventType,
        String contentType,
        String status,
        String objectKey,
        Long fileSize
) {

    public static SendRequestUploadRequestResult of(SendRequestUploadEventType eventType, SendRequestUpload upload) {

        return new SendRequestUploadRequestResult(
                upload.getId(),
                eventType,
                upload.contentType(),
                upload.getState().currentStateCode().name(),
                upload.objectKey(),
                upload.fileSize()
        );
    }
}
