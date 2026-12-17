package com.ums.orchestration.domain.upload.state;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import com.ums.orchestration.domain.common.exception.SendRequestUploadDomainException;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public class SendRequestUploadRequestState implements SendRequestUploadState {

    @Override
    public SendRequestUploadState handle(SendRequestUploadEventType eventType, SendRequestUpload sendRequestUpload) {
        SendRequestUploadStatus status = eventType.transferToState();
        switch (status) {
            case COMPLETE, PENDING -> {
                return status.createStatus();
            }
        }
        throw SendRequestUploadDomainException.transitionToState(this, status);
    }

    @Override
    public SendRequestUploadStatus currentStateCode() {
        return SendRequestUploadStatus.REQUEST;
    }
}