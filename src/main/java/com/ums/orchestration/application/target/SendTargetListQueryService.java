package com.ums.orchestration.application.target;

import com.ums.orchestration.domain.target.SendTargetRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class SendTargetListQueryService {
    private final SendTargetRequestRepository repository;

}
