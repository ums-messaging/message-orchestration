package com.ums.orchestration.adaptor.out.persistance.jpa.adapter;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestProcessEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.SendRequestProcessJpaRepository;
import com.ums.orchestration.common.code.process.SendRequestProcessStatus;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.process.SendRequestProcessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class SendRequestProcessRepositoryAdapter implements SendRequestProcessRepository {
    private final SendRequestProcessJpaRepository repository;

    @Override
    public SendRequestProcess save(SendRequestProcess process) {
        return repository.save(process.toEntity()).toDomain();
    }

    @Override
    @Transactional
    public List<SendRequestProcess> findByStatus(SendRequestProcessStatus status) {
        List<SendRequestProcessEntity> findList = repository.findAllByStatus(status.name());
        return findList.stream()
                .map(entity -> entity.updateStatus("HOLDING"))
                .map(SendRequestProcessEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public SendRequestProcess markStatus(Long id, SendRequestProcess process) {
        SendRequestProcessEntity entity = repository.findById(id).orElseThrow();
        entity.updateStatus(process.getStatus().name());
        entity.updatePublishedAt(process.getPublishedAt());
        return entity.toDomain();
    }

    @Override
    @Transactional
    public void increaseRetryCount(Long id, int retryCount) {
        SendRequestProcessEntity entity = repository.findById(id).orElseThrow();
        entity.updateRetryCount(retryCount);
    }
}
