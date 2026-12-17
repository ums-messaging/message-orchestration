package com.ums.orchestration.adaptor.out.persistance.querydsl;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.QSendTargetRequestEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetRequestEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.SendTargetRequestQueryRepository;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupCountDto;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.DomainGroupListQuery;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.query.dto.TargetDuplicatedQuery;
import com.ums.orchestration.application.target.query.SendTargetGroupQuery;
import com.ums.orchestration.domain.target.SendTargetRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.util.List;

import static com.ums.orchestration.adaptor.out.persistance.jpa.entity.QSendTargetRequestEntity.sendTargetRequestEntity;

@Repository
@RequiredArgsConstructor
public class SendTargetRequestQueryRepositoryImpl implements SendTargetRequestQueryRepository {
    private final JPAQueryFactory factory;

    public List<SendTargetRequest> findByTargetKeysAndContacts(TargetDuplicatedQuery query) {
        QSendTargetRequestEntity target = sendTargetRequestEntity;
        return factory.selectFrom(target)
                .where(target.sendRequest.id.eq(query.sendRequestId())
                        .and(target.targetKey.in(query.targetKeyList())
                                        .or(target.contact.in(query.contacts())))
                )
                .fetch()
                .stream()
                .map(v-> v.toDomain(query.sendRequestId()))
                .toList();
    }

    @Override
    public List<SendTargetRequestEntity> findListBySendRequestIdAndGroupId(Long sendRequestId, SendTargetGroupQuery query) {
        QSendTargetRequestEntity sendTargetRequest = sendTargetRequestEntity;

        List<SendTargetRequestEntity> results = factory.selectFrom(sendTargetRequest)
                .join(sendTargetRequestEntity, sendTargetRequestEntity)
                .fetchJoin()
                .where(sendTargetRequest.sendRequest.id.eq(sendRequestId)
                            .and(sendTargetRequest.groupId.eq(query.groupId())
                            .and(sendTargetRequest.groupKey.eq(query.groupKey())))
                ).fetch();
        return results;
    }

    @Override
    public List<DomainGroupCountDto> findGroupKeyCount(Long sendRequestId) {
        List<DomainGroupCountDto> resultList = factory.select(
                        Projections.constructor(DomainGroupCountDto.class,
                                sendTargetRequestEntity.groupKey,
                                sendTargetRequestEntity.count()
                        )
                )
                .from(sendTargetRequestEntity)
                .where(
                        sendTargetRequestEntity.sendRequest.id.eq(sendRequestId)
                                .and(sendTargetRequestEntity.groupKey.isNotNull())

                )
                .groupBy(sendTargetRequestEntity.groupKey)
                .fetch();
        return resultList;
    }


    @Override
    public List<SendTargetRequestEntity> findTargets(DomainGroupListQuery query, Long lastId) {
        BooleanBuilder builder = new BooleanBuilder();
        builder.and(sendTargetRequestEntity.sendRequest.id.eq(query.sendRequestId()));
        builder.and(sendTargetRequestEntity.groupKey.eq(query.groupKey()));

        if(lastId!=null) {
            builder.and(sendTargetRequestEntity.id.gt(lastId));
        }

        return factory
                .selectFrom(sendTargetRequestEntity)
                .where(builder)
                .orderBy(sendTargetRequestEntity.id.asc())
                .limit(query.partitionSize())
                .fetch();
    }

    @Override
    public List<SendTargetGroupStatusDto> findBySendRequestIdGroupByStatus(Long sendRequestId) {
        return factory.select(
                Projections.constructor(
                        SendTargetGroupStatusDto.class,
                        sendTargetRequestEntity.status,
                        sendTargetRequestEntity.count()
                ))
                .from(sendTargetRequestEntity)
                .where(sendTargetRequestEntity.sendRequest.id.eq(sendRequestId))
                .groupBy(sendTargetRequestEntity.status)
                .fetch();
    }

    @Override
    public List<SendTargetRequestEntity> findAllBySendRequestIdAndContactsIn(Long sendRequestId, List<String> contacts) {
        return factory.selectFrom(sendTargetRequestEntity)
                .where(
                        sendTargetRequestEntity.sendRequest.id.eq(sendRequestId)
                                .and(sendTargetRequestEntity.contact.in(contacts))
                ).fetch();
    }
}

