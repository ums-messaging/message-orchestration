package com.ums.orchestration.domain.process;

import com.ums.orchestration.common.code.process.SendRequestProcessStatus;

import java.util.List;

public interface SendRequestProcessRepository {
    SendRequestProcess save(SendRequestProcess process);
    List<SendRequestProcess> findByStatus(SendRequestProcessStatus status);
    SendRequestProcess markStatus(Long id, SendRequestProcess process);
    void increaseRetryCount(Long id, int retryCount);
}
