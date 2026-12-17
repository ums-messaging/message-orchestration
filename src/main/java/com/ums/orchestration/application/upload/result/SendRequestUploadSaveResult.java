package com.ums.orchestration.application.upload.result;

import com.ums.orchestration.domain.upload.ProvideUrl;
import com.ums.orchestration.domain.upload.SendRequestUpload;

import java.time.LocalDateTime;

public record SendRequestUploadSaveResult(
        Long id,
        String type,
        String status,
        String key,
        String url,
        LocalDateTime createdAt,
        LocalDateTime expiredAt
        ) {

    public static SendRequestUploadSaveResult of(SendRequestUpload upload, ProvideUrl provideUrl) {
        return new SendRequestUploadSaveResult(
                upload.getId(),
                upload.getType().code(),
                upload.getState().currentStateCode().name(),
                upload.objectKey(),
                provideUrl.provideUrl(),
                upload.getCreatedAt(),
                provideUrl.expiredAt()
        );
    }
}
