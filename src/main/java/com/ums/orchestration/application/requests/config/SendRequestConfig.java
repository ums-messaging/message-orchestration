package com.ums.orchestration.application.requests.config;


import com.ums.orchestration.adaptor.in.config.properties.SendRequestProperties;

public record SendRequestConfig(
        int retryCount
) {
    public static SendRequestConfig of(SendRequestProperties properties) {
        return new SendRequestConfig(properties.getRetryCount());
    }
}
