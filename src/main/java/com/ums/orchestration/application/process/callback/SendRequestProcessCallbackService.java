package com.ums.orchestration.application.process.callback;

import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.domain.process.SendRequestProcess;

public interface SendRequestProcessCallbackService {
    boolean supports(SendRequestProcessEventType eventType);
    void execute(SendRequestProcess process);
}
