package com.ums.orchestration.application.upload;

import com.ums.orchestration.adaptor.in.config.SendRequestUploadConfigProvider;
import com.ums.orchestration.adaptor.out.storage.AwsS3FileMetadataResponse;
import com.ums.orchestration.adaptor.out.storage.AwsS3Repository;
import com.ums.orchestration.application.common.mapper.EnumMapperFactory;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.upload.result.SendRequestUploadRequestResult;
import com.ums.orchestration.common.code.request.CommonCode;
import com.ums.orchestration.common.code.upload.SendRequestUploadEventType;
import com.ums.orchestration.domain.upload.FileUploadMetadata;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import com.ums.orchestration.domain.upload.SendRequestUploadRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SendRequestUploadRequestService {
    private final SendRequestUploadRepository repository;
    private final SendRequestUploadConfigProvider provider;
    private final EnumMapperFactory factory;
    private final AwsS3Repository fileRepository;
    private final SendRequestUploadReportService updateService;

    public SendRequestUploadRequestResult request(Long uploadId) {
        SendRequestUpload findUpload = repository.findById(uploadId);
        AwsS3FileMetadataResponse response = fileRepository.getFileMetadata(findUpload.objectKey());
        EnumMapperValue contentType = factory.findEnumMapperValue(CommonCode.FILE_CONTENT_TYPE, response.contentType());
        FileUploadMetadata metadata = FileUploadMetadata.of(contentType, response.contentLength(), provider.getFileLimitSize());
        SendRequestUploadEventType eventType = findUpload.requestFileUpload(response.key(), metadata);
        repository.save(findUpload);
//        updateService.updateStatus(eventType, findUpload);
        return SendRequestUploadRequestResult.of(eventType, findUpload);
    }
}

