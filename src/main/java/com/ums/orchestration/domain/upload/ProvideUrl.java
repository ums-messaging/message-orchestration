package com.ums.orchestration.domain.upload;

import com.ums.orchestration.adaptor.out.storage.PresigendUrlResponse;
import java.time.LocalDateTime;
import java.time.ZoneId;

public record ProvideUrl (
        String objectKey,
        String provideUrl,
        LocalDateTime expiredAt
) {
    public static ProvideUrl of(SendRequestUpload upload, String objectKey, PresigendUrlResponse response) {
        LocalDateTime toExpiredAt = LocalDateTime.ofInstant(response.expiredAt(), ZoneId.of("Asia/Seoul"));
        ProvideUrl provideUrl = new ProvideUrl(
                objectKey,
                response.presignedUrl(),
                toExpiredAt
        );
        return provideUrl;
    }
    public static ProvideUrl of(String objectKey, String provideUrl, LocalDateTime expiredAt) {
        return new ProvideUrl(
                objectKey,
                provideUrl,
                expiredAt
        );
    }
    public static ProvideUrl of(String objectKey) {
        return new ProvideUrl(objectKey, null, null);
    }
}
