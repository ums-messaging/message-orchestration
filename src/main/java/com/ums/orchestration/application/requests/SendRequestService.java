package com.ums.orchestration.application.requests;

import com.ums.orchestration.application.common.exception.DbProcessException;
import com.ums.orchestration.application.common.exception.SendRequestBusinessException;
import com.ums.orchestration.application.common.exception.code.SendRequestErrorCode;
import com.ums.orchestration.application.requests.command.SendRequestCreateCommand;
import com.ums.orchestration.application.requests.model.SendRequestCreateResult;
import com.ums.orchestration.application.requests.result.SendRequestContext;
import com.ums.orchestration.application.requests.async.publisher.SendRequestUploadEventPublisher;
import com.ums.orchestration.application.upload.command.SendRequestUploadRequestCommand;
import com.ums.orchestration.domain.request.SendRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SendRequestService {
    private final SendRequestCreateService createService;
    private final SendRequestUploadEventPublisher publisher;
    private final SendRequestValidateService service;


    @Transactional
    public SendRequestCreateResult create(SendRequestCreateCommand command) {
        try {
            SendRequestContext findContext = service.findSendRequestContext(command, null);
            SendRequestContext context = createService.save(command);
//            SendRequestContext context = service.findSendRequestContext(command, null);
            SendRequestUploadRequestCommand uploadCommand = SendRequestUploadRequestCommand.of(command, findContext);
//            repository.save(context.sendRequest());
            publisher.publish(uploadCommand);
            return SendRequestCreateResult.of(command.messageId(), context.sendRequest());
        } catch (DbProcessException e) {
            throw SendRequestBusinessException.of(SendRequestErrorCode.SAVE_ERROR, e.errorMessage());
        }
    }
}

