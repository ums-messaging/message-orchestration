package com.ums.orchestration.application.requests;

import com.ums.orchestration.domain.request.SendRequestRepository;
import com.ums.orchestration.domain.request.customer.CustomerRequestKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SendRequestQueryService {
    private final SendRequestRepository repository;

    public CustomerRequestKey findCustomerKey(String id, String key) {
//        if(repository.existsByCustomerIdAndCustomerKey(id, key)) {
//            throw new IllegalArgumentException("duplicated");
//        }
        return CustomerRequestKey.of(id, key);
    }
}
