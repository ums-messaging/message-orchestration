package com.ums.orchestration.config.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@Profile(value = "upload-consumer")
public class KafkaTopicConfig {

    @Bean
    public NewTopic messageUploadTopic(
            @Value("${kafka.topics.message-upload.name}") String name,
            @Value("${kafka.topics.message-upload.partitions}") int partitions,
            @Value("${kafka.topics.message-upload.replicas}") int replicas) {

        return TopicBuilder.name(name)
                .partitions(partitions)
                .replicas(replicas)
                .build();
    }
}
