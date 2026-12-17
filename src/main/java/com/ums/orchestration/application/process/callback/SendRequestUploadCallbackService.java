package com.ums.orchestration.application.process.callback;

import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.domain.process.SendRequestProcess;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestUploadCallbackService implements SendRequestProcessCallbackService {
    @Override
    public boolean supports(SendRequestProcessEventType eventType) {
        return SendRequestProcessEventType.SEND_REQUEST_UPLOAD == eventType;
    }

    @Override
    public void execute(SendRequestProcess process) {
        log.info("callback = {}", process.getAggregateId());
    }
}
