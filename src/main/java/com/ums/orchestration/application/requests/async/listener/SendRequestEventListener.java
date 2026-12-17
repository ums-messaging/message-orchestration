package com.ums.orchestration.application.requests.async.listener;

import com.ums.orchestration.adaptor.out.queue.payload.SendGroupRequestPayload;
import com.ums.orchestration.application.requests.async.SendRequestedEvent;
import com.ums.orchestration.application.process.handler.SendRequestProcessHandler;
import com.ums.orchestration.application.process.handler.SendRequestProcessHandlerFactory;
import com.ums.orchestration.application.target.result.DomainGroupTargetListResult;
import com.ums.orchestration.common.util.JsonUtil;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.process.SendRequestProcessRepository;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestEventListener {
    private final SendRequestProcessRepository processRepository;
    private final SendRequestRepository repository;
    private final SendRequestProcessHandlerFactory factory;

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void listen(SendRequestedEvent event) {
        SendRequest sendRequest = repository.findById(event.sendRequest().getId()).orElseThrow();
        SendRequestProcessHandler handler = factory.findHandler(event.eventType());
        List<DomainGroupTargetListResult> groupList = event.groupList();

        for (DomainGroupTargetListResult group : groupList) {
            SendGroupRequestPayload payload = SendGroupRequestPayload.of(sendRequest , group.domainGroup(), group.targetList());
            String json = JsonUtil.toJson(payload);
            SendRequestProcess process =
                    handler.handle(sendRequest, group.domainGroup(), json);
            processRepository.save(process);
        }
    }
}
