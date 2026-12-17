package com.ums.orchestration.adaptor.in.config.mapper;

import com.ums.orchestration.adaptor.in.config.properties.SendRequestProperties;
import com.ums.orchestration.application.requests.config.SendRequestConfig;
import org.springframework.stereotype.Component;

@Component
public class SendRequestConfigMapper {
    public SendRequestConfig toConfig(SendRequestProperties properties) {
        return SendRequestConfig.of(properties);
    }
}
