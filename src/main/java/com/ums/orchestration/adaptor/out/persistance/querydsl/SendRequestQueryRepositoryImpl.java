package com.ums.orchestration.adaptor.out.persistance.querydsl;

import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.SendRequestQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import static com.ums.orchestration.adaptor.out.persistance.jpa.entity.QScheduleEntity.scheduleEntity;
import static com.ums.orchestration.adaptor.out.persistance.jpa.entity.QSendRequestEntity.sendRequestEntity;
import static com.ums.orchestration.adaptor.out.persistance.jpa.entity.QSendRequestUploadEntity.sendRequestUploadEntity;


@Repository
@RequiredArgsConstructor
public class SendRequestQueryRepositoryImpl implements SendRequestQueryRepository {
    private final JPAQueryFactory queryFactory;

    public SendRequestWithUploadQueryDto findWithSendRequestUploadById(Long sendRequestId) {
        return queryFactory.select(
                Projections.constructor(
                        SendRequestWithUploadQueryDto.class,
                        sendRequestEntity,
                        sendRequestUploadEntity
                ))
                .from(sendRequestEntity)
                .join(sendRequestEntity.sendRequestUpload, sendRequestUploadEntity)
                .fetchJoin()
                .where(sendRequestEntity.id.eq(sendRequestId))
                .fetchOne();
    }

    @Override
    public SendRequestWithScheduleDto findWithScheduleById(Long id) {
        return queryFactory.select(
                Projections.constructor(
                        SendRequestWithScheduleDto.class,
                        scheduleEntity,
                        sendRequestEntity
                        )
        ).from(sendRequestEntity)
                .join(sendRequestEntity.schedule, scheduleEntity)
                .fetchJoin()
                .where(sendRequestEntity.id.eq(id))
                .fetchOne();
    }
}
