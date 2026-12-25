package com.ums.orchestration.config.observability;

import io.micrometer.observation.ObservationRegistry;
import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.redis.ClientResourcesBuilderCustomizer;
import org.springframework.boot.autoconfigure.transaction.TransactionManagerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.ConfigurableTransactionManager;
import org.springframework.transaction.TransactionExecution;
import org.springframework.transaction.TransactionExecutionListener;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "ums.telemetry.enabled", havingValue = "true")
public class StorageTelemetry {
    @Bean
    ClientResourcesBuilderCustomizer umsRedisTracing(ObservationRegistry registry) {
        return builder -> builder.tracing(new io.lettuce.core.tracing.MicrometerTracing(registry, "redis", false));
    }

    @Bean
    TransactionManagerCustomizer<ConfigurableTransactionManager> umsTransactionTiming(OpenTelemetry telemetry) {
        var tracer = telemetry.getTracer("ums.storage");
        return manager -> manager.addListener(new TransactionExecutionListener() {
            private final java.util.Map<TransactionExecution, Span> phases =
                    java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
            private void start(TransactionExecution tx, String name) {
                if (Span.current().getSpanContext().isSampled())
                    phases.put(tx, tracer.spanBuilder(name).startSpan());
            }
            private void end(TransactionExecution tx, Throwable failure) {
                var span = phases.remove(tx);
                if (span == null) return;
                if (failure != null) span.setStatus(StatusCode.ERROR);
                span.end();
            }
            public void beforeBegin(TransactionExecution tx) { start(tx, "transaction.begin"); }
            public void afterBegin(TransactionExecution tx, Throwable failure) { end(tx, failure); }
            public void beforeCommit(TransactionExecution tx) { start(tx, "transaction.commit"); }
            public void afterCommit(TransactionExecution tx, Throwable failure) { end(tx, failure); }
            public void beforeRollback(TransactionExecution tx) { start(tx, "transaction.rollback"); }
            public void afterRollback(TransactionExecution tx, Throwable failure) { end(tx, failure); }
        });
    }
}