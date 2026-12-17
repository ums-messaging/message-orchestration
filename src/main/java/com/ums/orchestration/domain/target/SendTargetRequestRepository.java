package com.ums.orchestration.domain.target;


import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupListQuery;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupResult;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.SendTargetGroupResult;
import com.ums.orchestration.application.target.query.SendTargetGroupQuery;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.domain.target.group.DomainGroup;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface SendTargetRequestRepository {
    List<SendTargetRequest> saveAll(Long requestId, List<SendTargetRequest> targets);
    Optional<SendTargetRequest> findById(Long id);
    List<SendTargetRequest> findByGroup(Long sendRequestId, SendTargetGroupQuery query);
    List<DomainGroupResult> findDomainGroupListBySendRequestId(Long sendRequestId, Integer batchSize);
    SendTargetGroupResult findTargetListByGroupKey(DomainGroupListQuery query, Long lastId);
    DomainGroup updateDomainGroupAndStatus(DomainGroup group, List<SendTargetRequest> targetList);
    List<SendTargetRequest> findSendTargetBySendRequestIdContactList(Long sendRequestId, List<String> contacts);
    int updateSendTargetResult(Long sendRequestId, List<SendTargetRequest> targetList);
    Map<SendTargetRequestStatusCode, Long> findSendTargetReport(Long sendRequestId);
}
