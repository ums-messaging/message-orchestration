package com.ums.orchestration.domain.upload.state;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import com.ums.orchestration.domain.common.exception.SendRequestUploadDomainException;
import com.ums.orchestration.domain.common.exception.code.SendRequestUploadErrorCode;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public class SendRequestUploadCompleteState implements SendRequestUploadState {
    @Override
    public SendRequestUploadState handle(SendRequestUploadEventType eventType, SendRequestUpload sendRequestUpload) {
        throw SendRequestUploadDomainException.of(SendRequestUploadErrorCode.ALREADY_COMPLETED_SEND_REQUEST_UPLOAD);
    }

    @Override
    public SendRequestUploadStatus currentStateCode() {
        return SendRequestUploadStatus.COMPLETE;
    }
}
