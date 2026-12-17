package com.ums.orchestration.domain.request.state;

import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.common.status.StatusStateEvent;
import com.ums.orchestration.domain.common.exception.SendRequestDomainException;
import com.ums.orchestration.domain.common.exception.code.SendRequestErrorCode;
import com.ums.orchestration.domain.request.SendRequest;
import lombok.EqualsAndHashCode;

public class SendRequestFailState implements SendRequestState {

    @Override
    public SendRequestStatus handle(SendRequestEventCode eventCode, SendRequest sendRequest) {
        throw SendRequestDomainException.of(this, eventCode.transferToState());
    }

    @Override
    public SendRequestStatus currentStatus() {
        return SendRequestStatus.SEND_ERROR;
    }
}
