package com.ums.orchestration.application.requests;

import com.ums.orchestration.application.common.exception.DbProcessException;
import com.ums.orchestration.application.common.exception.SendRequestBusinessException;
import com.ums.orchestration.application.common.exception.code.SendRequestErrorCode;
import com.ums.orchestration.application.requests.command.SendRequestCreateCommand;
import com.ums.orchestration.application.requests.model.SendRequestCreateResult;
import com.ums.orchestration.application.requests.result.SendRequestContext;
import com.ums.orchestration.application.upload.command.SendRequestUploadRequestCommand;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import com.ums.orchestration.domain.request.customer.CustomerRequestKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SendRequestCreateService {
    private final SendRequestRepository repository;

    @Transactional
    public SendRequestContext save(SendRequestCreateCommand command) {
        CustomerRequestKey key = CustomerRequestKey.of(command.customerId(), command.requestKey());
        SendRequest sendRequest = SendRequest.of(key, command, 0);

        try {
            SendRequestContext context = repository.save(sendRequest, command.uploadId());
            return context;
        } catch (DbProcessException e) {
            throw SendRequestBusinessException.of(SendRequestErrorCode.SAVE_ERROR, e.errorMessage());
        }
    }
}
