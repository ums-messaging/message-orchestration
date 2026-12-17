package com.ums.orchestration.application.requests.async.publisher;

import com.ums.orchestration.application.process.handler.SendRequestProcessHandler;
import com.ums.orchestration.application.process.handler.SendRequestProcessHandlerFactory;
import com.ums.orchestration.application.requests.async.SendRequestUploadRequestEvent;
import com.ums.orchestration.application.upload.command.SendRequestUploadRequestCommand;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.common.util.JsonUtil;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.process.SendRequestProcessRepository;
import com.ums.orchestration.domain.upload.SendRequestUpload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestUploadEventPublisher {
    private final SendRequestProcessRepository repository;
    private final SendRequestProcessHandlerFactory factory;


    @Transactional
    public SendRequestUpload publish(SendRequestUploadRequestCommand command) {
        SendRequestUploadRequestEvent event = SendRequestUploadRequestEvent.of(command);
        SendRequestProcessHandler handler = factory.findHandler(SendRequestProcessEventType.SEND_REQUEST_UPLOAD);
        SendRequestProcess process = handler.handle(command.sendRequest(), null, JsonUtil.toJson(event));
        repository.save(process);
        return command.sendRequestUpload();
    }

}
