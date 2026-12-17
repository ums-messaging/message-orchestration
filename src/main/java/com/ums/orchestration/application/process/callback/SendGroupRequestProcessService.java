package com.ums.orchestration.application.process.callback;

import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.common.code.request.SendRequestStatus;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SendGroupRequestProcessService implements SendRequestProcessCallbackService {
    private final SendRequestRepository repository;

    @Override
    public boolean supports(SendRequestProcessEventType eventType) {
        return SendRequestProcessEventType.SEND_GROUP_REQUEST == eventType;
    }

    @Override
    @Transactional
    public void execute(SendRequestProcess process) {
        Long sendRequestId = process.getAggregateId();
        SendRequest sendRequest = repository.findById(sendRequestId).orElseThrow();
        log.info("send.status = {}",sendRequest.getState().currentStatus().name());
        if(sendRequest.getState().currentStatus() != SendRequestStatus.SENDING) {
            sendRequest.sendStart();
            repository.updateStatus(sendRequest);
            log.info("[{}] send.start...", sendRequest.customerRequestId());
        }
    }
}
