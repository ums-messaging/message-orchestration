package com.ums.orchestration.domain.target.state;


import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.domain.common.status.StatusState;
import com.ums.orchestration.domain.common.status.StatusStateEvent;

public class SendTargetCompleteState implements SendTargetRequestState {

    @Override
    public SendTargetRequestStatusCode currentStateCode() {
        return SendTargetRequestStatusCode.COMPLETED;
    }
}
