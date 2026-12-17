package com.ums.orchestration.adaptor.out.storage;

import java.time.Instant;
import java.util.Map;

public record AwsS3FileMetadataResponse(
        String key,
        String contentType,
        Long contentLength,
        Instant lastModified,
        Map<String, String> metadata
) {
}
