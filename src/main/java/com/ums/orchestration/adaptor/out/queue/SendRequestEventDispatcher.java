package com.ums.orchestration.adaptor.out.queue;


import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;
import org.springframework.kafka.support.SendResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface SendRequestEventDispatcher {
    boolean supports(String mode);
    CompletableFuture<SendResult<String, Object>> publish(String topic, DomainGroup domainGroup, List<SendTargetRequest> targetList);
}
