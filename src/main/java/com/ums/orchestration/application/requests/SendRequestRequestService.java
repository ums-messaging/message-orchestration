package com.ums.orchestration.application.requests;

import com.ums.orchestration.application.requests.async.publisher.SendRequestEventPublisher;

import com.ums.orchestration.application.requests.result.SendRequestContext;
import com.ums.orchestration.application.requests.result.SendRequestQueryResult;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import com.ums.orchestration.domain.schedule.Schedule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SendRequestRequestService {
    private final SendRequestEventPublisher publisher;
    private final SendRequestRepository repository;
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SendRequest request(Long id) {
        SendRequestContext context = repository.findWithScheduleById(id).orElseThrow();
        SendRequest sendRequest = context.sendRequest();
        sendRequest.requestSend(context.schedule());
        repository.updateStatus(sendRequest);
        publisher.publish(sendRequest);
        return sendRequest;
    }
}
