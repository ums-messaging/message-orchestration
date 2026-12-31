package com.ums.orchestration.config.monitoring;

import io.micrometer.core.instrument.binder.jvm.ExecutorServiceMetrics;
import io.micrometer.prometheusmetrics.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadPoolExecutor;

import static org.assertj.core.api.Assertions.assertThat;

class BindersMetricsTest {
//    @Test
    void factoryAndRejectionSemantics() {
        var registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
        var beans = new DefaultListableBeanFactory();
        beans.registerSingleton("registry", registry);
        var post = PoolMonitoring.poolMonitoringProcessor(
                beans.getBeanProvider(io.micrometer.core.instrument.MeterRegistry.class));
        var factory = new DefaultKafkaConsumerFactory<String,String>(Map.of());
        post.postProcessAfterInitialization(factory, "factory");
        post.postProcessAfterInitialization(factory, "factory");
        assertThat(factory.getListeners()).hasSize(1);

        var executor = new ThreadPoolTaskExecutor();
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        try {
            var pool = executor.getThreadPoolExecutor();
            new ExecutorServiceMetrics(pool, "test", List.of()).bindTo(registry);
            post.postProcessAfterInitialization(executor, "test");
            var executed = new java.util.concurrent.atomic.AtomicBoolean();
            pool.getRejectedExecutionHandler().rejectedExecution(() -> executed.set(true), pool);
            assertThat(executed).isTrue();
            assertThat(registry.scrape()).contains("executor_pool_max_threads",
                    "ums_executor_caller_runs_total{name=\"test\"} 1.0");
        } finally { executor.shutdown(); }
    }
}