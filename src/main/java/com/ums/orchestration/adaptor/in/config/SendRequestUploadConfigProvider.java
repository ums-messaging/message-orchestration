package com.ums.orchestration.adaptor.in.config;

import com.ums.orchestration.adaptor.in.config.mapper.SendRequestUploadConfigMapper;
import com.ums.orchestration.adaptor.in.config.properties.SendRequestUploadProperties;
import com.ums.orchestration.application.upload.config.SendRequestUploadConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SendRequestUploadConfigProvider {
    private final SendRequestUploadConfigMapper mapper;
    private final SendRequestUploadProperties properties;

    public SendRequestUploadConfig load() {
        log.info("send.request.properties = {}", properties.toString());
        return mapper.toUploadConfig(properties);
    }

    public Long getFileLimitSize() {
        return properties.getFileLimitSize();
    }

}
