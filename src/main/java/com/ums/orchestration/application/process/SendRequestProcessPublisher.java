package com.ums.orchestration.application.process;

import com.ums.orchestration.adaptor.out.queue.kafka.SendRequestProcessKafkaDispatcher;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.process.SendRequestProcessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestProcessPublisher {
    private final SendRequestProcessRepository repository;
    private final SendRequestProcessKafkaDispatcher dispatcher;

    @Transactional
    public CompletableFuture<SendResult<String, Object>> publish(SendRequestProcess process) {
        CompletableFuture<SendResult<String, Object>> future = dispatcher.publish(process);
        future.whenComplete(io.opentelemetry.context.Context.current().wrapConsumer((result, ex) -> {
            if(ex != null) {
                process.increaseRetryCount();
                repository.increaseRetryCount(process.getId(), process.getRetryCount());
            } else {
                process.markPublish();
                repository.markStatus(process.getId(), process);
            }
        }));
        return future;
    }
}
