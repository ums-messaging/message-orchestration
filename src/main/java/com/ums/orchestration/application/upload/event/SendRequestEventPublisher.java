package com.ums.orchestration.application.upload.event;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import com.ums.orchestration.domain.upload.state.SendRequestUploadState;

public interface SendRequestEventPublisher {
    boolean supports(SendRequestUploadEventType eventType);
    void publish(SendRequestUpload sendRequestUpload);
}
