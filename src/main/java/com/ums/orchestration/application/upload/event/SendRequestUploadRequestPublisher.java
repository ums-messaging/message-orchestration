package com.ums.orchestration.application.upload.event;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import com.ums.orchestration.domain.upload.SendRequestUploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SendRequestUploadRequestPublisher {
    private final SendRequestUploadRepository repository;
    private final ApplicationEventPublisher publisher;

    public void publish(SendRequestUploadEventType eventType,
                            SendRequestUpload sendRequestUpload) {

    }
}
