package com.ums.orchestration.domain.request.state;

import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.common.exception.SendRequestUploadDomainException;
import com.ums.orchestration.domain.common.exception.code.SendRequestUploadErrorCode;
import com.ums.orchestration.domain.request.SendRequest;

public class SendRequestUploadErrorState implements SendRequestState {
    @Override
    public SendRequestStatus handle(SendRequestEventCode eventType, SendRequest sendRequestUpload) {
        throw SendRequestUploadDomainException.of(SendRequestUploadErrorCode.ALREADY_FAILED_SEND_REQUEST_UPLOAD);
    }

    @Override
    public SendRequestStatus currentStatus() {
        return SendRequestStatus.UPLOAD_ERROR;
    }
}
