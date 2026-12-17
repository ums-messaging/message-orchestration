package com.ums.orchestration.application.channel;

import com.ums.orchestration.adaptor.out.api.message.ChannelMessageClient;
import com.ums.orchestration.common.code.request.ChannelType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ChannelClientFactory {
    private final List<ChannelMessageClient> clients;

    public ChannelMessageClient findChannelClient(ChannelType channelType) {
        return clients.stream()
                .filter(v -> v.supports(channelType))
                .findFirst()
                .orElseThrow();
    }
}
