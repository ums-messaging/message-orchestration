package com.ums.orchestration.domain.request;

import com.ums.orchestration.adaptor.in.queue.SendRequestUploadResult;
import com.ums.orchestration.application.requests.result.SendRequestContext;


import java.util.Optional;

public interface SendRequestRepository {
    Optional<SendRequest> findById(Long id);
    boolean existsByCustomerIdAndCustomerKey(String customerId, String customerKey);
    int save(SendRequest sendRequest);
    SendRequestContext save(SendRequest sendRequest, Long uploadId);
    void updateStatus(SendRequest sendRequest);
    SendRequestUploadResult countByIdAndGroupByTargetStatus(Long sendRequestId);
    Optional<SendRequestContext> findWithScheduleById(Long id);
}
