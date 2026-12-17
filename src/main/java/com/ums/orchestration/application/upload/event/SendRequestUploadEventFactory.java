package com.ums.orchestration.application.upload.event;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SendRequestUploadEventFactory {
    private final List<SendRequestEventPublisher> publishers;

    public SendRequestEventPublisher createSendRequestUploadEvent(SendRequestUploadEventType eventType) {
        return publishers.stream()
                .filter(publisher -> publisher.supports(eventType))
                .findFirst()
                .orElseThrow();
    }
}
