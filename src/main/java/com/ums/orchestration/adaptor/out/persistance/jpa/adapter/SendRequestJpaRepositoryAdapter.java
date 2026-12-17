package com.ums.orchestration.adaptor.out.persistance.jpa.adapter;


import com.ums.orchestration.adaptor.in.queue.SendRequestUploadResult;
import com.ums.orchestration.adaptor.out.persistance.jdbc.SendRequestJdbcTemplate;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.ScheduleEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestUploadEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.*;
import com.ums.orchestration.adaptor.out.persistance.querydsl.SendRequestWithScheduleDto;
import com.ums.orchestration.adaptor.out.persistance.querydsl.SendRequestWithUploadQueryDto;
import com.ums.orchestration.application.common.exception.DbProcessException;
import com.ums.orchestration.application.common.exception.code.DbErrorCode;
import com.ums.orchestration.application.requests.result.SendRequestContext;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class SendRequestJpaRepositoryAdapter implements SendRequestRepository {
    private final SendRequestUploadJpaRepository uploadRepository;
    private final ScheduleJpaRepository scheduleRepository;
    private final SendRequestJpaRepository repository;
    private final SendRequestQueryRepository queryRepository;
    private final SendRequestJdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public Optional<SendRequest> findById(Long id) {
        return repository.findById(id)
                .map(SendRequestEntity::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCustomerIdAndCustomerKey(String customerId, String customerKey) {
        return repository.existsByCustomerIdAndCustomerKey(customerId, customerKey);
    }

    @Override
    @Transactional
    public int save(SendRequest sendRequest) {
        try {
            return jdbcTemplate.save(sendRequest.toEntity(), sendRequest.getScheduleId(), sendRequest.getUploadId());
        } catch (DuplicateKeyException e) {
            boolean exists = repository.existsByCustomerIdAndCustomerKey(sendRequest.customerId(), sendRequest.customerRequestId());
            if(exists) {
                throw DbProcessException.of(DbErrorCode.DUPLICATED_KEY_ERROR, "CUSTOMER_REQUEST_ID", sendRequest.customerRequestId());
            }
            throw DbProcessException.of(DbErrorCode.DB_ERROR, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            throw DbProcessException.of(DbErrorCode.REQUIRED_VALIDATE, e.getMessage());
        }
    }

    @Override
    @Transactional
    public SendRequestContext save(SendRequest domain, Long uploadId) {
        SendRequestEntity entity = domain.toEntity();
//        if(repository.existsByCustomerIdAndCustomerKey(domain.customerId(), domain.customerRequestId())) {
//            throw DbProcessException.of(DbErrorCode.DUPLICATED_KEY_ERROR, "CUSTOMER_KEY", domain.customerRequestId());
//        }
//        ScheduleEntity schedule = scheduleRepository.findById(domain.getScheduleId())
//                .orElseThrow(() -> DbProcessException.of(DbErrorCode.NOT_FOUND, "SCHEDULE", domain.getScheduleId()));
//        SendRequestUploadEntity requestUpload = uploadRepository.findById(uploadId).orElseThrow();
        ScheduleEntity schedule = entityManager.getReference(ScheduleEntity.class, domain.getScheduleId());
        SendRequestUploadEntity requestUpload = entityManager.getReference(SendRequestUploadEntity.class, domain.getUploadId());
        entity.assignSchedule(schedule);
        entity.assignSendRequestUpload(requestUpload);
        SendRequestEntity saved = repository.save(entity);
        return Optional.ofNullable(saved)
                .map(SendRequestEntity::toDomain)
                .map(v -> SendRequestContext.of(null, v, null))
                .orElseThrow();
    }

    @Override
    @Transactional
    public void updateStatus(SendRequest sendRequest) {
//        SendRequestEntity entity = repository.findById(sendRequest.getId()).orElseThrow();
//        entity.update(sendRequest);
//        repository.save(entity);
        int result = jdbcTemplate.updateStatus(sendRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public SendRequestUploadResult countByIdAndGroupByTargetStatus(Long sendRequestId) {
       SendRequestWithUploadQueryDto queryDto = queryRepository.findWithSendRequestUploadById(sendRequestId);
       return SendRequestUploadResult.of(queryDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SendRequestContext> findWithScheduleById(Long id) {
        SendRequestWithScheduleDto dto = queryRepository.findWithScheduleById(id);
        return Optional.ofNullable(SendRequestContext.of(dto.schedule().toDomain(), dto.sendRequest().toDomain()));
    }
}
