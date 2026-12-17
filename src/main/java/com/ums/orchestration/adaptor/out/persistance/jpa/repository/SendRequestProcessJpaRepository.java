package com.ums.orchestration.adaptor.out.persistance.jpa.repository;

import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestProcessEntity;
import com.ums.orchestration.domain.process.SendRequestProcess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SendRequestProcessJpaRepository extends JpaRepository<SendRequestProcessEntity, Long> {
    List<SendRequestProcessEntity> findAllByStatus(String status);
}
