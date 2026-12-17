package com.ums.orchestration.application.target.result;

import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;

import java.util.List;

public record DomainGroupTargetListResult(
        DomainGroup domainGroup,
        List<SendTargetRequest> targetList
) {
}
