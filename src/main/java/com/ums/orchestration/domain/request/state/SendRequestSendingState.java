package com.ums.orchestration.domain.request.state;

import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.common.exception.SendRequestDomainException;
import com.ums.orchestration.domain.request.SendRequest;

public class SendRequestSendingState implements SendRequestState {

    @Override
    public SendRequestStatus handle(SendRequestEventCode eventCode, SendRequest sendRequest) {
        SendRequestStatus status = eventCode.transferToState();
        switch (status) {
            case SEND_COMPLETED , SEND_ERROR-> {
                return status;
            }
        }
        throw SendRequestDomainException.of(this, status);
    }

    @Override
    public SendRequestStatus currentStatus() {
        return SendRequestStatus.SENDING;
    }
}
