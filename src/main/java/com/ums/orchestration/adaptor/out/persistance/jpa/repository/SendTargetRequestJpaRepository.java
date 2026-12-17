package com.ums.orchestration.adaptor.out.persistance.jpa.repository;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendTargetRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface SendTargetRequestJpaRepository extends JpaRepository<SendTargetRequestEntity, Long> {
    List<SendTargetRequestEntity> findAllBySendRequestIdAndContactIsIn(Long sendRequestId, List<String> contacts);
}
