package com.ums.orchestration.application.requests.async.listener;

import com.ums.orchestration.adaptor.in.config.SendRequestUploadConfigProvider;
import com.ums.orchestration.adaptor.out.api.message.ChannelMessageClient;
import com.ums.orchestration.adaptor.out.api.message.request.ChannelSendRequest;
import com.ums.orchestration.application.channel.ChannelClientFactory;
import com.ums.orchestration.application.common.exception.BusinessException;
import com.ums.orchestration.application.common.exception.SendRequestBusinessException;
import com.ums.orchestration.application.common.exception.code.SendRequestErrorCode;
import com.ums.orchestration.application.requests.SendRequestStatusService;
import com.ums.orchestration.application.upload.reader.command.SendRequestUploadReadCommand;
import com.ums.orchestration.application.upload.reader.SendRequestUploadFileReader;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.application.upload.reader.model.SendRequestUploadReadRowResult;
import com.ums.orchestration.application.requests.async.SendRequestUploadRequestEvent;
import com.ums.orchestration.application.upload.config.SendRequestUploadConfig;
import com.ums.orchestration.common.code.request.ChannelType;
import com.ums.orchestration.common.code.request.SendRequestEventCode;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestUploadEventListener {
    private final SendRequestUploadConfigProvider provider;
    private final SendRequestUploadFileReader reader;
    private final SendRequestStatusService statusService;
    private final SendRequestRepository repository;
    private final ChannelClientFactory factory;

//    @Async("targetGroupUploadExecutor")
//    @EventListener
//    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void listen(SendRequestUploadRequestEvent event) {
        Long id = event.sendRequestId();
        SendRequest sendRequest = repository.findById(id).orElseThrow(()-> SendRequestBusinessException.of(SendRequestErrorCode.NOT_FOUND, event.sendRequestId()));
        try {
            SendRequestUploadConfig config = provider.load();
            SendRequestUploadReadCommand command = SendRequestUploadReadCommand.of(event,  config);
            ChannelMessageClient client = factory.findChannelClient(ChannelType.valueOf(event.channelType()));
            ChannelSendRequest request = ChannelSendRequest.of(event);
            SendRequestUploadReadContext context = client.findMessage(request);
            SendRequestUploadReadRowResult result = reader.read(command, context);
            printSendTargetUploadResult(sendRequest.getCustomerRequestKey().getCustomerkey(), context, config.batchSize());
            sendRequest.uploadComplete();
            statusService.updateStatus(sendRequest, SendRequestEventCode.SEND_UPLOAD_REQUEST_COMPLETE);
            log.info("[{}] commit", event.customerKey());
        } catch (BusinessException e) {
            sendRequest.uploadError(e.getMessage());
            statusService.updateStatus(sendRequest, SendRequestEventCode.SEND_UPLOAD_REQUEST_COMPLETE);
        }
    }

    private void printSendTargetUploadResult(String customerKey, SendRequestUploadReadContext context, int batchSize) {
        log.info("[{}][{}] totalCount ={}, batchSize = {} , partitionSize = {}, groupCount = {}, successCount = {}, failCount = {}",
                Thread.currentThread().getName(),
                customerKey,
                context.getTotalCount(),
                batchSize,
                context.getPartitionSize(),
                context.getGroupCount(),
                context.getSuccessCount(),
                context.getFailCount()
        );
    }
}
