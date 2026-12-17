package com.ums.orchestration.domain.request.state;

import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.common.status.StatusStateEvent;
import com.ums.orchestration.domain.common.exception.SendRequestDomainException;
import com.ums.orchestration.domain.common.exception.code.SendRequestErrorCode;
import com.ums.orchestration.domain.request.SendRequest;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class SendRequestRequestState implements SendRequestState {
    @Override
    public SendRequestStatus handle(SendRequestEventCode eventCode, SendRequest sendRequest) {
        SendRequestStatus status = eventCode.transferToState();
        switch (status) {
            case SENDING -> {
                return status;
            }
        }
        throw SendRequestDomainException.of(this, status);
    }

    @Override
    public SendRequestStatus currentStatus() {
        return SendRequestStatus.REQUEST;
    }
}
