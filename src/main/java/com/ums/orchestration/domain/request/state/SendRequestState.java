package com.ums.orchestration.domain.request.state;

import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.domain.common.status.StatusState;
import com.ums.orchestration.domain.common.status.StatusStateEvent;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.request.SendRequest;

public interface SendRequestState extends StatusState {
    SendRequestStatus handle(SendRequestEventCode eventCode, SendRequest sendRequest);
    SendRequestStatus currentStatus();
}
