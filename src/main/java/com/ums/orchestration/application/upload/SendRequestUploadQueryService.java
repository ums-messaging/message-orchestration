package com.ums.orchestration.application.upload;

import com.ums.orchestration.adaptor.out.persistance.jpa.repository.SendRequestUploadQueryRepository;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import com.ums.orchestration.domain.upload.SendRequestUploadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SendRequestUploadQueryService {
    private final SendRequestUploadRepository repository;

    public SendRequestUpload findSendRequestUpload(Long uploadId) {
        return repository.findById(uploadId);
    }
}
