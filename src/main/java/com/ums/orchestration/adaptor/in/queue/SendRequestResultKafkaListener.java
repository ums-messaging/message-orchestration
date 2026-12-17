package com.ums.orchestration.adaptor.in.queue;

import com.ums.orchestration.adaptor.in.queue.paylod.SendTargetResultPayload;
import com.ums.orchestration.application.requests.SendRequestResultService;
import com.ums.orchestration.application.target.SendTargetRequestUpdateService;
import com.ums.orchestration.application.target.command.SendTargetResultCommand;
import com.ums.orchestration.application.upload.SendRequestUploadReportService;
import com.ums.orchestration.common.code.target.SendTargetRequestStatusCode;
import com.ums.orchestration.common.util.JsonUtil;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.request.SendRequestRepository;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.SendTargetRequestRepository;
import com.ums.orchestration.domain.target.SendTargetResultList;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Profile("result-consumer")
@Component
@RequiredArgsConstructor
public class SendRequestResultKafkaListener {
    private final SendTargetRequestUpdateService updateService;
    private final SendRequestResultService resultService;


//    @KafkaListener(
//            topics = "send-target-success-result",
//            groupId = "email-send-target-result",
//            containerFactory = "emailSendListenerFactory"
//    )
    public void listen(ConsumerRecord<String, String> record, Acknowledgment ack) {
        String recordValue = record.value();
        List<SendTargetResultPayload> resultList = JsonUtil.toList(recordValue, SendTargetResultPayload.class);
        try {
            Map<Long, List<SendTargetResultPayload>> payloadList = resultList.stream()
                    .collect(Collectors.groupingBy(SendTargetResultPayload::sendRequestId));

            List<SendRequest> sendRequests = payloadList.entrySet()
                    .stream().map(entry -> {
                        Long sendRequestId = entry.getKey();
                        log.info("result.update.start = {}");
                        List<SendTargetResultCommand> commandList = entry.getValue().stream()
                                .map(v -> SendTargetResultCommand.of(SendTargetRequestStatusCode.COMPLETED, v))
                                .toList();
                        SendTargetResultList result = updateService.updateResult(sendRequestId, commandList);
                        return resultService.updateSendResult(sendRequestId, result);
                    }).toList();
            for (SendRequest sendRequest : sendRequests) {
                log.info("send.request.result = {}", sendRequest.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}
