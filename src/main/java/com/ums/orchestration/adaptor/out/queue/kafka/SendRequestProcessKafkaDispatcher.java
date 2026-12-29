package com.ums.orchestration.adaptor.out.queue.kafka;

import com.ums.orchestration.domain.process.SendRequestProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class SendRequestProcessKafkaDispatcher  {
    private final KafkaTemplate<String, Object> template;

    public SendRequestProcessKafkaDispatcher(@Qualifier("kafkaTemplate") KafkaTemplate<String, Object> template) {
        this.template = template;
    }

    public CompletableFuture<SendResult<String, Object>> publish(SendRequestProcess process) {
        CompletableFuture<SendResult<String, Object>> future = template.send(process.getTopic(), process.getProcessKey(), process.getPayload());
        printKafkaResult(process, future);
        return future;
    }

    private void printKafkaResult(SendRequestProcess payload, CompletableFuture<SendResult<String, Object>> future) {
        future.whenComplete(io.opentelemetry.context.Context.current().wrapConsumer((res, ex) -> {
                    if (ex != null) {
                        log.error("❌ Kafka publish failed", ex);
                    } else {
                        log.info(
                                "✅ [{}] Kafka published topic={}, partition={}, offset={}",
                                payload.getProcessKey(),
                                res.getRecordMetadata().topic(),
                                res.getRecordMetadata().partition(),
                                res.getRecordMetadata().offset()
                        );
                    }
                }));
    }
}
