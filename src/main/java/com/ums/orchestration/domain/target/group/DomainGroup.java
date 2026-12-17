package com.ums.orchestration.domain.target.group;

import com.github.f4b6a3.tsid.TsidCreator;

public record DomainGroup (
        Long sendRequestId,
        Long groupId,
        String groupKey
) {

    public static DomainGroup of(Long sendRequestId, String groupKey) {
        return new DomainGroup(
                sendRequestId,
                TsidCreator.getTsid().toLong(),
                groupKey
        );
    }

    public static DomainGroup of(Long sendRequestId, Long groupId, String groupKey) {
        return new DomainGroup(
                sendRequestId,
                groupId,
                groupKey
        );
    }
}
