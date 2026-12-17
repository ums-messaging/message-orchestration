package com.ums.orchestration.adaptor.out.persistance.jpa.adapter;


import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetErrorEntity;
import com.ums.orchestration.adaptor.out.persistance.jpa.repository.SendTargetErrorJpaRepository;
import com.ums.orchestration.domain.target.SendTargetError;
import com.ums.orchestration.domain.target.SendTargetErrorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class SendTargetErrorJpaAdapter implements SendTargetErrorRepository {
    private final SendTargetErrorJpaRepository repository;

    @Override
    public void saveAll(List<SendTargetError> errorList) {
        List<SendTargetErrorEntity> entityList = errorList.stream().map(SendTargetError::toEntity)
                .toList();
        repository.saveAllAndFlush(entityList);
    }
}