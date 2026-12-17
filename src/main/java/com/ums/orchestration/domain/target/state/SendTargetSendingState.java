package com.ums.orchestration.domain.target.state;


import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;

public class SendTargetSendingState implements SendTargetRequestState {

    @Override
    public SendTargetRequestStatusCode currentStateCode() {
        return SendTargetRequestStatusCode.SENDING;
    }
}
