package com.ums.orchestration.application.target.query;

import com.ums.orchestration.domain.target.group.DomainGroup;

public record SendTargetGroupQuery(
        Long groupId,
        String groupKey
) {
    public static SendTargetGroupQuery of(DomainGroup group) {
        return new SendTargetGroupQuery(group.groupId(), group.groupKey());
    }
}
