package com.ums.orchestration.adaptor.out.api.message;

import com.ums.orchestration.adaptor.out.api.message.request.ChannelSendRequest;
import com.ums.orchestration.adaptor.out.api.message.response.ChannelResponse;
import com.ums.orchestration.adaptor.out.api.message.response.EmailMessageResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "email-message-service"
)
public interface EmailMessageClient {
    @PostMapping("/api/v1/send-requests")
    EmailMessageResponse validate(@RequestBody ChannelSendRequest request);
}
