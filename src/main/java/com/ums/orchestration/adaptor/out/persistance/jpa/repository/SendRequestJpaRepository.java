package com.ums.orchestration.adaptor.out.persistance.jpa.repository;


import com.ums.orchestration.adaptor.out.persistance.jpa.entity.SendRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SendRequestJpaRepository extends JpaRepository<SendRequestEntity, Long> {
    boolean existsByCustomerIdAndCustomerKey(String customerId, String customerKey);
}
