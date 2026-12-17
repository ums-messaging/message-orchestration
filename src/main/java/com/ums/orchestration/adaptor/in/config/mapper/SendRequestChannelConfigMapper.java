package com.ums.orchestration.adaptor.in.config.mapper;

import com.ums.orchestration.adaptor.in.config.properties.SendRequestChannelProperties;
import com.ums.orchestration.common.code.request.ChannelType;
import org.springframework.stereotype.Component;

@Component
public class SendRequestChannelConfigMapper {
    public String findTopicByChannel(ChannelType channelType, SendRequestChannelProperties properties) {
        switch (channelType) {
            case EMAIL -> {
                return properties.getEmail().getTopic();
            }
        }
        return null;
    }
}
