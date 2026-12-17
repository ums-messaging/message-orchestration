package com.ums.orchestration.config.observability;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.support.ContextPropagatingTaskDecorator;
import org.springframework.kafka.config.AbstractKafkaListenerContainerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "ums.telemetry.enabled", havingValue = "true")
public class AsyncTelemetry {
    public static void decorate(ThreadPoolTaskExecutor executor) {
        var observations = new ContextPropagatingTaskDecorator();
        executor.setTaskDecorator(task -> io.opentelemetry.context.Context.current().wrap(observations.decorate(task)));
    }

    @Bean
    static BeanPostProcessor umsContextPropagation() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessBeforeInitialization(Object bean, String name) {
                if (bean instanceof KafkaTemplate<?, ?> template) template.setObservationEnabled(true);
                if (bean instanceof AbstractKafkaListenerContainerFactory<?, ?, ?> factory)
                    factory.getContainerProperties().setObservationEnabled(true);
                if (bean instanceof ThreadPoolTaskExecutor executor)
                    decorate(executor);
                return bean;
            }
        };
    }
}