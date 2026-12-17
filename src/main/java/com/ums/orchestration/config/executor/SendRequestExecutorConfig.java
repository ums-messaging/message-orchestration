package com.ums.orchestration.config.executor;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@RequiredArgsConstructor
public class SendRequestExecutorConfig {

    @Bean(name = "sendRequestExecutor")
    public ThreadPoolTaskExecutor sendRequestExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(30);        // 워크로드에 맞게 조정
        executor.setMaxPoolSize(60);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("send-request-");
        executor.initialize();
        return executor;
    }
}
