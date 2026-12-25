package com.ums.orchestration.application.channel;

import com.ums.orchestration.adaptor.out.api.message.ChannelMessageClient;
import com.ums.orchestration.adaptor.out.api.message.EmailMessageClient;
import com.ums.orchestration.adaptor.out.api.message.request.ChannelSendRequest;
import com.ums.orchestration.adaptor.out.api.message.response.EmailMessageResponse;
import com.ums.orchestration.application.common.mapper.EnumMapperType;
import com.ums.orchestration.application.process.handler.SendRequestProcessHandler;
import com.ums.orchestration.application.process.handler.SendRequestProcessHandlerFactory;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;
import com.ums.orchestration.common.code.process.SendRequestProcessEventType;
import com.ums.orchestration.common.code.request.ChannelType;
import com.ums.orchestration.common.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailChannelMessageClient implements ChannelMessageClient {
    private final SendRequestProcessHandlerFactory factory;
    private final EmailMessageClient client;

    @Override
    public boolean supports(EnumMapperType channelValue) {
        ChannelType channelType = ChannelType.valueOf(channelValue.code());
        return ChannelType.EMAIL == channelType;
    }

    @Override
    public SendRequestUploadReadContext findMessage(ChannelSendRequest request) {
        log.info("message.id = {}",request.messageId());
        EmailMessageResponse response = client.validate(request);
        EmailResponseBody body = JsonUtil.toObject(response.details(), EmailResponseBody.class);
        if (!Objects.equals(request.requestId(), body.requestId())) {
            throw new IllegalArgumentException();
        }
        return new EmailTargetReadContext(request, body);
    }

    @Override
    public SendRequestUploadReadContext publishSendRequest(ChannelSendRequest channelRequest) {
        SendRequestProcessHandler handler = factory.findHandler(SendRequestProcessEventType.SEND_REQUEST_CREATE);
        return null;
    }
}
