package com.ums.orchestration.domain.upload.state;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import com.ums.orchestration.domain.common.exception.SendRequestUploadDomainException;
import com.ums.orchestration.domain.common.exception.code.SendRequestUploadErrorCode;
import com.ums.orchestration.domain.common.status.StatusStateEvent;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class SendRequestUploadCreateState implements SendRequestUploadState {

    @Override
    public SendRequestUploadState handle(SendRequestUploadEventType eventType, SendRequestUpload sendRequestUpload) {
        SendRequestUploadStatus nextState = eventType.transferToState();
        switch (nextState) {
            case READY -> {
                return nextState.createStatus();
            }
        }
        throw SendRequestUploadDomainException.of(SendRequestUploadErrorCode.COULD_NOT_CHANGE_STATE,
                this.currentStateCode().name(), nextState.createStatus().currentStateCode());
    }

    @Override
    public SendRequestUploadStatus currentStateCode() {
        return SendRequestUploadStatus.CREATE;
    }
}