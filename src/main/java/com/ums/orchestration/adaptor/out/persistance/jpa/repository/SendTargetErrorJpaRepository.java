package com.ums.orchestration.adaptor.out.persistance.jpa.repository;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetErrorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SendTargetErrorJpaRepository extends JpaRepository<SendTargetErrorEntity, Long> {
    long countBySendRequestId(Long sendRequestId);
}
