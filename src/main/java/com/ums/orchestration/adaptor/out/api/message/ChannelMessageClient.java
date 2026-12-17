package com.ums.orchestration.adaptor.out.api.message;


import com.ums.orchestration.adaptor.out.api.message.request.ChannelSendRequest;
import com.ums.orchestration.application.common.mapper.EnumMapperSelector;
import com.ums.orchestration.application.upload.reader.context.SendRequestUploadReadContext;

public interface ChannelMessageClient extends EnumMapperSelector {
    SendRequestUploadReadContext findMessage(ChannelSendRequest channelRequest);
    SendRequestUploadReadContext publishSendRequest(ChannelSendRequest channelRequest);
}
