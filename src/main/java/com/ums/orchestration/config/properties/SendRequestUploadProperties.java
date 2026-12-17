package com.ums.orchestration.config.properties;

import lombok.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

@RefreshScope
@ConfigurationProperties(prefix = "target.upload")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SendRequestUploadProperties {
    private String bucket;
    private String mode;
    private String prefixUploadKey;
    private String prefixDownloadKey;
    private Integer batchSize;
    private Integer jsonLimitSize;
    private Long fileLimitSize;
    private Integer partitionSize;
}