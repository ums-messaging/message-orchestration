package com.ums.orchestration.adaptor.out.api.message.request;


import com.ums.orchestration.application.requests.async.SendRequestUploadRequestEvent;
import com.ums.orchestration.application.requests.command.SendRequestCreateCommand;
import com.ums.orchestration.common.code.request.ChannelType;

public record ChannelSendRequest(
     Long requestId,
     ChannelType channelType,
     Long uploadId,
     String messageId,
     String senderKey
) {
   public static ChannelSendRequest of(SendRequestUploadRequestEvent event) {
       return new ChannelSendRequest(
               event.sendRequestId(),
               ChannelType.valueOf(event.channelType()),
               event.uploadId(),
               event.messageId(),
               event.senderKey()
        );
   }
}