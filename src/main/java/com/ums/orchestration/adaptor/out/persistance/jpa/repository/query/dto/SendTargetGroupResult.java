package com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto;


import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetRequestEntity;
import com.ums.orchestration.domain.target.SendTargetRequest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public record SendTargetGroupResult(
        Long lastId,
        Map<Integer, List<SendTargetRequest>> targetListMap
) {
    public static SendTargetGroupResult of(Long sendRequestId, List<SendTargetRequestEntity> targetList, int partitionSize) {
        Long lastId = null;
        if(!targetList.isEmpty()) {
            lastId = targetList.get(targetList.size()-1).getId();
        }
        return new SendTargetGroupResult(
                lastId,
                IntStream.range(0, targetList.size())
                        .boxed()
                        .collect(Collectors.groupingBy(
                                idx -> idx / partitionSize,
                                Collectors.mapping(idx -> targetList.get(idx).toDomain(sendRequestId),
                                        Collectors.toList())
                        ))
        );
    }
}
