package com.ums.orchestration.application.upload;

import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import com.ums.orchestration.domain.upload.SendRequestUploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SendRequestUploadReportService {
    private final SendRequestUploadRepository repository;

    @Transactional
    public void updateStatus(SendRequestUploadEventType eventType, SendRequestUpload sendRequestUpload) {
        sendRequestUpload.publishEvent(eventType);
        repository.save(sendRequestUpload);
    }
}
