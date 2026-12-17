package com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestUploadEntity;

public record SendRequestUploadResultQueryDto(
        SendRequestUploadEntity sendRequestUpload,
        int totalCount,
        long successCount,
        long failCount
) {
}
