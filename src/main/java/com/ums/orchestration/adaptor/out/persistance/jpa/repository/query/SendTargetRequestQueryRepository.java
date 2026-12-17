package com.ums.orchestration.adaptor.out.persistance.jpa.repository.query;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetRequestEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupCountDto;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupListQuery;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.TargetDuplicatedQuery;
import com.ums.orchestration.adaptor.out.persistance.querydsl.SendTargetGroupStatusDto;
import com.ums.orchestration.application.target.query.SendTargetGroupQuery;
import com.ums.orchestration.domain.target.SendTargetRequest;

import java.util.List;

public interface SendTargetRequestQueryRepository {
    List<SendTargetRequest> findByTargetKeysAndContacts(TargetDuplicatedQuery query);
    List<SendTargetRequestEntity> findListBySendRequestIdAndGroupId(Long sendRequestId, SendTargetGroupQuery query);
    List<DomainGroupCountDto> findGroupKeyCount(Long sendRequestId);
    List<SendTargetRequestEntity> findTargets(DomainGroupListQuery query, Long lastId);
    List<SendTargetGroupStatusDto> findBySendRequestIdGroupByStatus(Long sendRequestId);
    List<SendTargetRequestEntity> findAllBySendRequestIdAndContactsIn(Long sendRequestId, List<String> contacts);
}
