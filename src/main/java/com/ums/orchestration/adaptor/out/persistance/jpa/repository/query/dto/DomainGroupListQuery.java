package com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto;


public record DomainGroupListQuery(
        Long sendRequestId,
        String groupKey,
        Integer batchSize,
        Integer partitionSize
) {
    public static DomainGroupListQuery of(DomainGroupResult result,  int batchSize, int
                                           partitionSize) {
        return new DomainGroupListQuery(
                result.sendRequestId(),
                result.groupKey(),
                batchSize,
                partitionSize
        );
    }
}
