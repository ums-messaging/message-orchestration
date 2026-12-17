package com.ums.orchestration.application.upload.result;

import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.SendRequestUploadResultQueryDto;
import com.ums.orchestration.domain.upload.SendRequestUpload;

public record SendRequestUploadReportResult(
        SendRequestUpload sendRequestUpload,
        int totalCount,
        int successCount,
        int failCount
) {
    public static SendRequestUploadReportResult of(SendRequestUploadResultQueryDto queryResult) {
        return new SendRequestUploadReportResult(
                queryResult.sendRequestUpload().toDomain(),
                queryResult.totalCount(),
                (int) queryResult.successCount(),
                (int) queryResult.failCount());
    }
}
