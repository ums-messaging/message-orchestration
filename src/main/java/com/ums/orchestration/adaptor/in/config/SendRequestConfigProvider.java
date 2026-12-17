package com.ums.orchestration.adaptor.in.config;

import com.ums.orchestration.adaptor.in.config.mapper.SendRequestConfigMapper;
import com.ums.orchestration.adaptor.in.config.properties.SendRequestProperties;
import com.ums.orchestration.application.requests.config.SendRequestConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SendRequestConfigProvider {
    private final SendRequestConfigMapper mapper;
    private final SendRequestProperties properties;

    public SendRequestConfig loadConfig() {
        return mapper.toConfig(properties);
    }
}
