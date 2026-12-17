package com.ums.orchestration.adaptor.in.config;

import com.ums.orchestration.adaptor.in.config.mapper.SendRequestChannelConfigMapper;
import com.ums.orchestration.adaptor.in.config.properties.SendRequestChannelProperties;
import com.ums.orchestration.common.code.request.ChannelType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SendRequestChannelConfigProvider {
    private final SendRequestChannelProperties properties;
    private final SendRequestChannelConfigMapper mapper;

    public String getTopic(ChannelType channelType) {
        return mapper.findTopicByChannel(channelType, properties);
    }
}
