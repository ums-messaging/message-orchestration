package com.ums.orchestration.application.process.handler;

import com.ums.orchestration.adaptor.in.config.SendRequestChannelConfigProvider;
import com.ums.orchestration.adaptor.out.queue.payload.SendGroupRequestPayload;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.domain.process.SendRequestEventAggregate;
import com.ums.orchestration.domain.process.SendRequestProcess;
import com.ums.orchestration.domain.process.SendRequestPublishData;
import com.ums.orchestration.domain.request.SendRequest;
import com.ums.orchestration.domain.target.SendTargetRequest;
import com.ums.orchestration.domain.target.group.DomainGroup;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestCreateProcessHandler implements SendRequestProcessHandler {
    private final SendRequestChannelConfigProvider provider;

    @Override
    public boolean supports(EnumMapperType eventType) {
        EnumMapperType target = SendRequestProcessEventType.SEND_REQUEST_CREATE;
        return target.code().equals(eventType.code());
    }

    @Override
    public SendRequestProcess handle(SendRequest sendRequest, DomainGroup group, String json) {
        String topic = provider.getTopic(sendRequest.getChannelType());
        String processKey = String.valueOf(group.groupId());
        SendRequestPublishData publishData = SendRequestPublishData.of(topic, processKey, json);
        SendRequestEventAggregate eventAggregate = createEventAggregate(group.groupId());
        return SendRequestProcess.of(publishData, eventAggregate);
    }

    private SendRequestEventAggregate createEventAggregate(Long groupId) {
        return new SendRequestEventAggregate(
                SendRequestProcessEventType.SEND_GROUP_REQUEST,
                groupId,
                "SEND_GROUP_REQUEST"
        );
    }
}