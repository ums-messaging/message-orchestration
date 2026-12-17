package com.ums.orchestration.domain.target.state;


import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.domain.common.status.StatusState;

public interface SendTargetRequestState extends StatusState {
    SendTargetRequestStatusCode currentStateCode();
}
