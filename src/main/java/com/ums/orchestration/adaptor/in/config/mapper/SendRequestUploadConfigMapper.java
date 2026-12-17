package com.ums.orchestration.adaptor.in.config.mapper;

import com.ums.orchestration.adaptor.in.config.properties.SendRequestUploadProperties;
import com.ums.orchestration.application.upload.config.SendRequestUploadConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SendRequestUploadConfigMapper {

    public SendRequestUploadConfig toUploadConfig(SendRequestUploadProperties properties) {
        return new SendRequestUploadConfig(properties.getBucket(),
                    properties.getDir(),
                properties.getBatchSize()
        );
    }
}
