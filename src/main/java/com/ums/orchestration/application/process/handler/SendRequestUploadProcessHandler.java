package com.ums.orchestration.application.process.handler;

import com.github.f4b6a3.uuid.UuidCreator;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.adaptor.in.queue.paylod.SendRequestUploadPayload;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.common.util.JsonUtil;
import com.ums.orchestration.domain.process.SendRequestEventAggregate;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.process.SendRequestPublishData;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SendRequestUploadProcessHandler implements SendRequestProcessHandler {

    @Override
    public boolean supports(EnumMapperType mapperValue) {
        return SendRequestProcessEventType.SEND_REQUEST_UPLOAD.name().equals(mapperValue.code());
    }

    @Override
    public SendRequestProcess handle(SendRequest sendRequest, DomainGroup domainGroup, String json) {
        String topic = "send-request-upload";
        String processKey = String.valueOf(UuidCreator.getTimeOrdered().toString());
        SendRequestPublishData publishData = SendRequestPublishData.of(topic, processKey, json);
        SendRequestEventAggregate eventAggregate = new SendRequestEventAggregate(SendRequestProcessEventType.SEND_REQUEST_UPLOAD, sendRequest.getUploadId(), "SEND_REQUEST_UPLOAD");
        return SendRequestProcess.of(publishData, eventAggregate);
    }
}
