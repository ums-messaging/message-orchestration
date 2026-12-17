package com.ums.orchestration.adaptor.out.queue.kafka;

import com.ums.orchestration.adaptor.out.queue.SendRequestEventDispatcher;
import com.ums.orchestration.adaptor.out.queue.payload.SendGroupRequestPayload;
import com.ums.orchestration.common.util.JsonUtil;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class SendRequestEventKafkaDispatcher implements SendRequestEventDispatcher {
    private final SendRequestRepository repository;
    private final KafkaTemplate<String, Object> template;

    public SendRequestEventKafkaDispatcher(@Qualifier("kafkaTemplate") KafkaTemplate<String, Object> template,
                                           SendRequestRepository repository) {
        this.template = template;
        this.repository = repository;
    }

    @Override
    public boolean supports(String mode) {
        return "kafka".equals(mode);
    }

    public CompletableFuture<SendResult<String, Object>> publish(String topic,
                                                                 DomainGroup domainGroup,
                                                                 List<SendTargetRequest> targetList) {
        SendRequest sendRequest = repository.findById(domainGroup.sendRequestId()).orElseThrow();
        sendRequest.sendStart();
        repository.updateStatus(sendRequest);
        SendGroupRequestPayload payload = SendGroupRequestPayload.of(sendRequest, domainGroup, targetList);

        CompletableFuture<SendResult<String, Object>> future = template.send(topic,
                String.valueOf(domainGroup.groupId()), JsonUtil.toJson(payload)
        );

        printKafkaResult(payload, future);
        return future;
    }

    private void printKafkaResult(SendGroupRequestPayload payload, CompletableFuture<SendResult<String, Object>> future) {
        future.whenComplete(io.opentelemetry.context.Context.current().wrapConsumer((res, ex) -> {
                    if (ex != null) {
                        log.error("❌ Kafka publish failed", ex);
                    } else {
                        log.info(
                                "✅ [{}][{}] Kafka published topic={}, partition={}, offset={}",
                                payload.customerKey(),
                                payload.sendRequestId(),
                                res.getRecordMetadata().topic(),
                                res.getRecordMetadata().partition(),
                                res.getRecordMetadata().offset()
                        );
                    }
                }));
    }
}
