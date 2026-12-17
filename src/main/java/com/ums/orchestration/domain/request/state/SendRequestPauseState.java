package com.ums.orchestration.domain.request.state;

import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.request.SendRequest;

public class SendRequestPauseState implements SendRequestState {

    @Override
    public SendRequestStatus handle(SendRequestEventCode eventCode, SendRequest sendRequest) {
        return null;
    }

    @Override
    public SendRequestStatus currentStatus() {
        return null;
    }
}
