package com.ums.orchestration.adaptor.in.queue;

import com.ums.orchestration.application.common.exception.BusinessException;
import com.ums.orchestration.application.common.exception.DbProcessException;
import com.ums.orchestration.application.requests.async.SendRequestUploadRequestEvent;
import com.ums.orchestration.application.requests.async.listener.SendRequestUploadEventListener;
import com.ums.orchestration.common.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;


@Slf4j
@Profile("upload-consumer")
@Component
@RequiredArgsConstructor
public class SendRequestUploadKafkaListener {
    private final SendRequestUploadEventListener listener;

    @KafkaListener(
            topics = "send-request-upload",
            groupId = "send-target-request-upload-group",
            containerFactory = "emailSendListenerFactory"
    )
    public void listen(ConsumerRecord<String, String> record, Acknowledgment ack) {
        String recordValue = record.value();
        SendRequestUploadRequestEvent event = JsonUtil.toObject(recordValue, SendRequestUploadRequestEvent.class);
        try {
            log.info("listener.thread.name = {}", Thread.currentThread().getName());
            listener.listen(event);
            ack.acknowledge();
        } catch (DbProcessException | BusinessException e) {
            log.error("db.error ", e);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("db.error ", e);
            ack.acknowledge();
        }
    }
}
