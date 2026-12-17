package com.ums.orchestration.application.target;

import com.ums.orchestration.domain.target.SendTargetRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class SendTargetRequestQueryService {
    private final SendTargetRequestRepository repository;


}
