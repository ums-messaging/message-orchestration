package com.ums.orchestration.application.upload;

import com.ums.orchestration.application.upload.command.SendRequestUploadCreateCommand;
import com.ums.orchestration.application.upload.factory.UploadUrlProvideFactory;
import com.ums.orchestration.application.upload.provider.SendRequestUploadUrlProvider;
import com.ums.orchestration.application.upload.result.SendRequestUploadSaveResult;
import com.ums.orchestration.domain.upload.ProvideUrl;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import com.ums.orchestration.domain.upload.SendRequestUploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SendRequestUploadService {
    private final UploadUrlProvideFactory urlFactory;
    private final SendRequestUploadRepository repository;

    @Transactional
    public SendRequestUploadSaveResult create(SendRequestUploadCreateCommand command) {
        SendRequestUpload upload = SendRequestUpload.of(command);
        SendRequestUploadUrlProvider provider = urlFactory.create(command.type());
        ProvideUrl provideUrl = provider.provide(upload, command.uploadKey());
        upload.assignProvideUrl(provideUrl);
        SendRequestUpload saved = repository.save(upload);
        return SendRequestUploadSaveResult.of(saved, provideUrl);
    }

}
