package com.ums.orchestration.application.upload.reader.model;

import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.common.code.upload.SendRequestUploadResultCode;


public record SendRequestUploadReadRowResult(
        SendRequestUploadReadContext context,
        SendRequestUploadResultCode resultCode,
        String errorMessage
        ) {
    public static SendRequestUploadReadRowResult of(SendRequestUploadReadContext context) {
        return new SendRequestUploadReadRowResult(
            context,
            SendRequestUploadResultCode.UPLOAD_SUCCESS, null
        );
    }
    public static SendRequestUploadReadRowResult of(SendRequestUploadReadContext context, SendRequestUploadResultCode code, String errorMessage) {
        return new SendRequestUploadReadRowResult(
                context,
                code,
                errorMessage
        );
    }
}
