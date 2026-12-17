package com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto;

public record DomainGroupCountDto(
        String domainKey,
        long totalCount
) {
}
