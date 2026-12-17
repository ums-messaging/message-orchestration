package com.ums.orchestration.application.upload.config;

public record SendRequestUploadConfig(
        String bucket,
        String uploadDir,
        int batchSize
) {
}
