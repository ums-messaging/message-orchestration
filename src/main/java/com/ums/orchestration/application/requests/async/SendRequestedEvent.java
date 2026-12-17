package com.ums.orchestration.application.requests.async;


import com.ums.orchestration.application.target.result.DomainGroupTargetListResult;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.common.code.request.ChannelType;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.target.SendTargetRequest;

import java.util.List;
import java.util.Map;

public record SendRequestedEvent(
        SendRequestProcessEventType eventType,
        SendRequest sendRequest,
        List<DomainGroupTargetListResult> groupList
) {
    public static SendRequestedEvent of(SendRequestProcessEventType eventType, SendRequest sendRequest,
                                        List<DomainGroupTargetListResult> groupList) {
        return new SendRequestedEvent(
                eventType,
                sendRequest,
                groupList
        );
    }
}
