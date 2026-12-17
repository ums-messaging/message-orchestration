package com.ums.orchestration.adaptor.out.storage;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class AwsS3Config {
    @Bean
    public S3Client s3Client(com.ums.orchestration.config.monitoring.S3MetricPublisher metrics) {
        return S3Client.builder()
                .region(Region.AP_NORTHEAST_2)
                .credentialsProvider(DefaultCredentialsProvider.create())
                .overrideConfiguration(config -> config.addMetricPublisher(metrics))
                .build();
    }
}
