package com.ums.orchestration.application.requests;

import com.ums.orchestration.adaptor.in.queue.SendRequestUploadResult;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import com.ums.orchestration.domain.target.SendTargetRequestRepository;
import com.ums.orchestration.domain.target.SendTargetResultList;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class SendRequestResultService {
    private final SendRequestRepository repository;
    private final SendTargetRequestRepository targetRepository;

    @Transactional
    public SendRequest updateSendResult(Long sendRequestId, SendTargetResultList resultList) {
        SendRequestUploadResult result = repository.countByIdAndGroupByTargetStatus(sendRequestId);
        Map<SendTargetRequestStatusCode, Long> sendTargetReport = targetRepository.findSendTargetReport(sendRequestId);
        SendRequest sendRequest = result.sendRequest();
        sendRequest.updateSendResultReport(result.successCount(), sendTargetReport);
        repository.updateStatus(sendRequest);
        return sendRequest;
    }
}
