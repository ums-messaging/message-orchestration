package com.ums.orchestration.adaptor.out.persistance.jpa.adapter;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.ScheduleEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.ScheduleJpaRepository;
import com.ums.orchestration.application.common.exception.DbProcessException;
import com.ums.orchestration.application.common.exception.code.DbErrorCode;
import com.ums.orchestration.domain.schedule.Schedule;
import com.ums.orchestration.domain.schedule.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ScheduleJpaRepositoryAdapter implements ScheduleRepository {
    private final ScheduleJpaRepository repository;

    @Override
    public Schedule findById(Long id) {
        return repository.findById(id).map(ScheduleEntity::toDomain)
                .orElseThrow(() -> DbProcessException.of(DbErrorCode.NOT_FOUND, id, "SCHEDULE"));
    }
}
