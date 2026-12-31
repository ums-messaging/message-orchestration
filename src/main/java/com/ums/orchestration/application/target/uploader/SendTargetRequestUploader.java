package com.ums.orchestration.application.target.uploader;

import com.ums.orchestration.adaptor.in.queue.paylod.SendRequestUploadPayload;
import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetRowPayload;
import com.ums.orchestration.application.process.handler.SendRequestProcessHandler;
import com.ums.orchestration.application.process.handler.SendRequestProcessHandlerFactory;
import com.ums.orchestration.application.target.SendTargetErrorService;
import com.ums.orchestration.application.target.SendTargetListUploadService;
import com.ums.orchestration.application.target.result.SendTargetUploadResult;
import com.ums.orchestration.application.upload.reader.command.SendRequestUploadReadCommand;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.common.code.target.SendTargetErrorTypeCode;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.common.util.JsonUtil;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.process.SendRequestProcessRepository;
import com.ums.orchestration.domain.process.SendRequestPublishData;
import com.ums.orchestration.domain.target.SendTargetError;
import com.ums.orchestration.domain.target.SendTargetRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;


@Slf4j
@Component
public class SendTargetRequestUploader {
    private final SendTargetListUploadService uploader;
    private final SendTargetErrorService errorService;
    private final ThreadPoolTaskExecutor executor;

    public SendTargetRequestUploader(SendTargetListUploadService uploader,
                                     SendTargetErrorService errorService,
                                     SendRequestProcessHandlerFactory factory,
                                     SendRequestProcessRepository processRepository,
                                     @Qualifier("targetUploadReadExecutor") ThreadPoolTaskExecutor executor) {
        this.uploader = uploader;
        this.errorService = errorService;
        this.executor = executor;
    }

    public Consumer<List<SendTargetRowPayload>> getSendTargetRequestUploader(SendRequestUploadReadCommand command) {
        Consumer<List<SendTargetRowPayload>> consumer = rows -> {
                try {
                    CompletableFuture<SendTargetUploadResult> future = CompletableFuture.supplyAsync(() -> {
                        long startMs = System.currentTimeMillis();
                        List<SendTargetRequest> successList = findListByStateCode(command.sendRequestId(), rows);
                        SendTargetUploadResult uploadResult = uploader.upload(command.sendRequestId(), command.customerKey(), successList);
                        log.info("batch.size = {}, upload.time = {}", rows.size(), System.currentTimeMillis()-startMs);
                        return uploadResult;
                    }, executor).thenApply(io.opentelemetry.context.Context.current().wrapFunction(v -> {
//                        List<SendTargetError> errorList = findTargetErrorList(rows, v.errorList());
//                        if (!errorList.isEmpty()) {
//                            List<SendTargetError> savedErrorList = errorService.saveAll(errorList);
//                        }
                        log.info("[{}] totalCount = {}, succeedCount = {}, failCount = {}, resultMessage = {}",
                                command.customerKey(),
                                v.totalCount(),
                                v.successCount(),
                                v.failCount(),
                                v.messages()
                        );
                        return v;
                    })).whenComplete(io.opentelemetry.context.Context.current().wrapConsumer((result, ex) -> {
                        if (ex != null) {
                            log.error("[upload.async.error]", ex);
                        }
                    }));
//                    SendRequestProcessHandler handler = factory.findHandler(SendRequestProcessEventType.SEND_REQUEST_UPLOAD);
//                    SendRequestUploadPayload payload = SendRequestUploadPayload.of(command.sendRequest().getId(), rows);
//                    SendRequestProcess process = handler.handle(command.sendRequest(), null, JsonUtil.toJson(payload));
//                    processRepository.save(process);
                } catch (Exception e) {
                    throw e;
                }
            };
        return consumer;
    }

//    private List<SendTargetError> findTargetErrorList(List<SendTargetRequest> rows, List<SendTargetError> errorList) {
//        return Stream.concat(
//                errorList.stream(),
//                findListByStateCode(rows, SendTargetRequestStatusCode.ERROR)
//                        .stream()
//                        .map(v -> SendTargetError.of(v, SendTargetErrorTypeCode.UPLOAD_ERROR))
//        ).toList();
//    }

    private List<SendTargetRequest> findListByStateCode(Long id, List<SendTargetRowPayload> rows) {
        return rows.stream()
                .filter(r -> r.isSuccess())
                .map(r -> SendTargetRequest.of(id, r))
                .toList();
    }
}
