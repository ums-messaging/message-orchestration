package com.ums.orchestration.domain.upload.state;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import com.ums.orchestration.domain.common.exception.SendRequestUploadDomainException;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public class SendRequestUploadReadyState implements SendRequestUploadState {
    @Override
    public SendRequestUploadState handle(SendRequestUploadEventType eventType, SendRequestUpload sendRequestUpload) {
        SendRequestUploadStatus nextStatus = eventType.transferToState();
        switch (nextStatus) {
            case CREATE, REQUEST -> {
                return nextStatus.createStatus();
            }
        }
        throw SendRequestUploadDomainException.transitionToState(this, nextStatus);
    }

    @Override
    public SendRequestUploadStatus currentStateCode() {
        return SendRequestUploadStatus.READY;
    }
}