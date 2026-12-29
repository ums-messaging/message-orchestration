package com.ums.orchestration.adaptor.out.scheduler;

import com.ums.orchestration.adaptor.out.queue.kafka.SendRequestProcessKafkaDispatcher;
import com.ums.orchestration.application.process.SendRequestProcessPublisher;
import com.ums.orchestration.application.process.callback.SendRequestProcessCallbackService;
import com.ums.orchestration.common.code.process.SendRequestProcessStatus;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.process.SendRequestProcessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Profile("scheduler")
@Component
@RequiredArgsConstructor
public class SendRequestProcessEventScheduler {
    private final List<SendRequestProcessCallbackService> callbackServices;
    private final SendRequestProcessPublisher publisher;
    private final SendRequestProcessRepository repository;

    @Scheduled(fixedDelay = 1000)
    public void publishEvent() {
        List<SendRequestProcess> processList = repository.findByStatus(SendRequestProcessStatus.READY);
        if(processList.size() > 0) {
            log.info("read.process.size={}", processList.size());
        }
        List<CompletableFuture<SendResult<String, Object>>> futures =
                processList.stream()
                .map(v -> publisher.publish(v))
                .toList();

//        CompletableFuture.allOf(
//                futures.stream().toArray(CompletableFuture[]::new)
//        );

//                .thenAccept(io.opentelemetry.context.Context.current().wrapConsumer(result -> {
//             processList.stream()
//                    .forEach(p -> {
//                        SendRequestProcessCallbackService service = callbackServices.stream()
//                                .filter(c -> c.supports(p.getEventType()))
//                                .findFirst()
//                                .orElseThrow();
//                        service.execute(p);
//                    });
//        }));
    }
}
