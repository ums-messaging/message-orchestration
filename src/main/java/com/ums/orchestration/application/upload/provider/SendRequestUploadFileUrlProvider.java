package com.ums.orchestration.application.upload.provider;

import com.ums.orchestration.adaptor.in.config.SendRequestUploadConfigProvider;
import com.ums.orchestration.adaptor.out.storage.AwsS3Repository;
import com.ums.orchestration.adaptor.out.storage.PresigendUrlResponse;
import com.ums.orchestration.application.common.exception.SendRequestUploadBusinessException;
import com.ums.orchestration.application.common.exception.code.SendRequestUploadErrorCode;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.common.mapper.EnumMapperValue;
import com.ums.orchestration.application.upload.config.SendRequestUploadConfig;
import com.ums.orchestration.common.code.upload.SendRequestUploadType;
import com.ums.orchestration.domain.upload.ProvideUrl;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.awscore.exception.AwsServiceException;


@Service
@RequiredArgsConstructor
public class SendRequestUploadFileUrlProvider implements SendRequestUploadUrlProvider {
    private final SendRequestUploadConfigProvider provider;
    private final AwsS3Repository fileRepository;

    @Override
    public boolean supports(EnumMapperType uploadType) {
        return SendRequestUploadType.FILE == SendRequestUploadType.valueOf(uploadType.code());
    }

    public ProvideUrl provide(SendRequestUpload upload, String objectKey) {
        try {
            String key = generateObjectKey(upload.getCustomerId(), objectKey);
            PresigendUrlResponse response = fileRepository.generateUploadUrl(key);
            return ProvideUrl.of(upload, key, response);
        } catch (AwsServiceException e) {
            throw SendRequestUploadBusinessException.of(SendRequestUploadErrorCode.UPLOAD_KEY_GENERATION_FAILED, e);
        }
    }

    private String generateObjectKey(String customerId, String uploadKey) {
        SendRequestUploadConfig config = provider.load();
        return config.uploadDir() + "/" + customerId + "/" + uploadKey;
    }
}
