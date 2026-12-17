package com.ums.orchestration.adaptor.out.persistance.jpa.adapter;


import com.ums.orchestration.adaptor.out.persistance.jdbc.SendRequestUploadJdbcTemplate;
import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestUploadEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.SendRequestUploadJpaRepository;
import com.ums.orchestration.application.common.exception.DbProcessException;
import com.ums.orchestration.application.common.exception.code.DbErrorCode;
import com.ums.orchestration.common.code.upload.SendRequestUploadStatus;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import com.ums.orchestration.domain.upload.SendRequestUploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;


@Repository
@Slf4j
@RequiredArgsConstructor
public class SendRequestUploadJpaRepositoryAdapter implements SendRequestUploadRepository {
    private final SendRequestUploadJpaRepository repository;
    private final SendRequestUploadJdbcTemplate jdbcTemplate;

    @Override
    @Transactional(readOnly = true)
    public SendRequestUpload findById(Long id) {
        return repository.findById(id)
                .map(SendRequestUploadEntity::toDomain)
                .orElseThrow(() -> DbProcessException.of(DbErrorCode.NOT_FOUND, id, "SEND_REQUEST_UPLOAD"));
    }

    @Override
    public SendRequestUpload save(SendRequestUpload upload) {
        SendRequestUploadEntity entity = upload.toEntity();
        SendRequestUploadEntity saved = repository.save(entity);
        return saved.toDomain();
    }

    @Override
    @Transactional(readOnly = true)
    public SendRequestUpload findByCustomerIdAndObjectKey(String customerId, String objectkey) {
        SendRequestUploadEntity entity = repository.findByCustomerIdAndObjectKeyEndsWith(customerId, objectkey).orElseThrow();
        return entity.toDomain();
    }

    @Override
    @Transactional
    public SendRequestUpload updateStatus(SendRequestUpload sendRequestUpload, SendRequestUploadStatus status) {
        int result = jdbcTemplate.updateStatus(sendRequestUpload.getId(), status, sendRequestUpload.getResultMessage());
        return sendRequestUpload;
    }
}

