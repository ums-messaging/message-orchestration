package com.ums.orchestration.adaptor.out.persistance.jpa.adapter;

import com.ums.orchestration.adaptor.out.persistance.jdbc.SendTargetRequestJdbcTemplate;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetRequestEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.SendRequestJpaRepository;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.SendTargetRequestJpaRepository;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.SendTargetRequestQueryRepository;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupCountDto;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupListQuery;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupResult;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.SendTargetGroupResult;
import com.ums.orchestration.adaptor.out.persistance.querydsl.SendTargetGroupStatusDto;
import com.ums.orchestration.application.target.query.SendTargetGroupQuery;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.SendTargetRequestRepository;
import com.ums.orchestration.domain.target.group.DomainGroup;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
public class SendTargetRequestJpaAdapter implements SendTargetRequestRepository {
    private final EntityManager entityManager;
    private final SendRequestJpaRepository sendRequestJpaRepository;
    private final SendTargetRequestJpaRepository repository;
    private final SendTargetRequestQueryRepository queryRepository;
    private final SendTargetRequestJdbcTemplate jdbcTemplate;

    @Override
    public List<SendTargetRequest> saveAll(Long sendRequestId, List<SendTargetRequest> targets) {
//        SendRequestEntity sendRequest = entityManager.getReference(SendRequestEntity.class, sendRequestId);
//        SendRequestEntity sendRequest = sendRequestJpaRepository.findById(sendRequestId).orElseThrow();
        List<SendTargetRequestEntity> entities = targets.stream()
                .map(v -> v.toEntity())
//                .map(v -> v.assignSendRequest(sendRequest))
                .toList();
        List<SendTargetRequestEntity> saved = jdbcTemplate.insertSendTargetList(sendRequestId, entities);
        return saved.stream()
                .map(v -> v.toDomain(sendRequestId))
                .toList();
//        return repository.saveAll(entities).stream()
//                .map(v -> v.toDomain(sendRequestId))
//                .toList();
    }

    @Override
    public Optional<SendTargetRequest> findById(Long id) {
        return repository.findById(id).map(v -> v.toDomain(id));
    }

    @Override
    public List<SendTargetRequest> findByGroup(Long sendRequestId, SendTargetGroupQuery query) {
        return queryRepository.findListBySendRequestIdAndGroupId(sendRequestId, query)
                .stream()
                .map(v -> v.toDomain(sendRequestId))
                .toList();
    }

    @Override
    public List<DomainGroupResult> findDomainGroupListBySendRequestId(Long sendRequestId, Integer partitionCount) {
        List<DomainGroupCountDto> groupCount = queryRepository.findGroupKeyCount(sendRequestId);
        return groupCount.stream()
                .map(count -> DomainGroupResult.of(sendRequestId, count, partitionCount))
                .toList();
    }

    @Override
    public SendTargetGroupResult findTargetListByGroupKey(DomainGroupListQuery query, Long lastId) {
        List<SendTargetRequestEntity> findTargetList = queryRepository.findTargets(query, lastId);
        return SendTargetGroupResult.of(query.sendRequestId(), findTargetList, query.partitionSize());
    }

    @Override
    public DomainGroup updateDomainGroupAndStatus(DomainGroup group, List<SendTargetRequest> targetList) {
        jdbcTemplate.updateSetGroupIdAndStatus(group.groupId(), targetList);
        return group;
    }

    @Override
    public List<SendTargetRequest> findSendTargetBySendRequestIdContactList(Long sendRequestId, List<String> contacts) {
        log.info("sendRequestId = {}", sendRequestId);
        List<SendTargetRequestEntity> findTargetList = queryRepository.findAllBySendRequestIdAndContactsIn(sendRequestId, contacts);
        return findTargetList.stream()
                .map(entity->entity.toDomain(sendRequestId))
                .toList();
    }

    @Override
    public int updateSendTargetResult(Long sendRequestId, List<SendTargetRequest> targetList) {

        return jdbcTemplate.updateSendTargetResult(sendRequestId, targetList);
    }

    @Override
    public Map<SendTargetRequestStatusCode, Long> findSendTargetReport(Long sendRequestId) {
        List<SendTargetGroupStatusDto> dtos = queryRepository.findBySendRequestIdGroupByStatus(sendRequestId);
        return dtos.stream()
                .collect(Collectors.toMap(v ->
                        SendTargetRequestStatusCode.valueOf(v.status()),
                        SendTargetGroupStatusDto::count)
                );
    }

}
