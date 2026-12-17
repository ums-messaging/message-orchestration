package com.ums.orchestration.config.monitoring;

import io.micrometer.core.instrument.*;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.*;
import org.springframework.kafka.core.*;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration(proxyBeanMethods = false)
public class PoolMonitoring {
    @Bean
    static BeanPostProcessor poolMonitoringProcessor(org.springframework.beans.factory.ObjectProvider<MeterRegistry> registries) {
        return new BeanPostProcessor() {
            @Override public Object postProcessAfterInitialization(Object bean, String name) {
                if (bean instanceof DefaultKafkaConsumerFactory<?, ?> factory
                        && factory.getListeners().stream().noneMatch(MicrometerConsumerListener.class::isInstance)) {
                    bindKafka(factory, registries.getObject());
                }
                if (bean instanceof ThreadPoolTaskExecutor executor) {
                    monitorRejections(executor, registries.getObject(), name);
                }
                return bean;
            }
        };
    }

    private static <K,V> void bindKafka(DefaultKafkaConsumerFactory<K,V> factory, MeterRegistry registry) {
        factory.addListener(new MicrometerConsumerListener<>(registry));
    }

    public static void monitorRejections(ThreadPoolTaskExecutor executor, MeterRegistry registry, String name) {
        var pool = executor.getThreadPoolExecutor();
        var handler = pool.getRejectedExecutionHandler();
        Counter rejected = registry.counter("ums.executor.rejections", "name", name);
        Counter caller = registry.counter("ums.executor.caller.runs", "name", name);
        pool.setRejectedExecutionHandler((task, owner) -> {
            rejected.increment();
            if (handler instanceof java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy && !owner.isShutdown())
                caller.increment();
            handler.rejectedExecution(task, owner);
        });
    }
}