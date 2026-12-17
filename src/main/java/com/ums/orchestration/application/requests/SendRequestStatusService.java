package com.ums.orchestration.application.requests;

import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SendRequestStatusService {
    private final SendRequestRepository repository;

    @Transactional
    public void updateStatus(SendRequest sendRequest, SendRequestEventCode eventCode) {
        sendRequest.publishEvent(eventCode);
        repository.updateStatus(sendRequest);
    }
}
