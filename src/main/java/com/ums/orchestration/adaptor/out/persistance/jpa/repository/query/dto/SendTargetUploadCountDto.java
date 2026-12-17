package com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto;

public record SendTargetUploadCountDto(
        long succeedCount,
        long failCount
) {
}
