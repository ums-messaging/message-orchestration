package com.ums.orchestration.domain.upload;

import com.ums.orchestration.application.upload.result.SendRequestUploadReportResult;

public record SendRequestUploadReport(
        int totalCount,
        int successCount,
        int failCount
) {

    public static SendRequestUploadReport of(SendRequestUploadReportResult result) {
        return null;
    }
}
