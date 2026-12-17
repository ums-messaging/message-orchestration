package com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto;

public record DomainGroupResult(
   Long sendRequestId,
   String groupKey,
   int partitionCount
) {
    public static DomainGroupResult of(Long sendRequestId, DomainGroupCountDto dto, int partitionSize) {
        return new DomainGroupResult(
                sendRequestId,
                dto.domainKey(),
                (int) (dto.totalCount() + partitionSize - 1) / partitionSize
        );
    }
}
