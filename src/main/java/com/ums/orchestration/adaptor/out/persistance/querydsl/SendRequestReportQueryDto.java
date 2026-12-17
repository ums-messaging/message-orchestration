package com.ums.orchestration.adaptor.out.persistance.querydsl;


public record SendRequestReportQueryDto(
        String status,
        String resultCode,
        long count
) {
}
