package com.ums.orchestration.adaptor.out.persistance.querydsl;

public record SendTargetGroupStatusDto(
        String status,
        long count
) {
}
