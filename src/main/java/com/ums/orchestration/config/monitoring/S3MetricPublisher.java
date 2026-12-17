package com.ums.orchestration.config.monitoring;

import io.micrometer.core.instrument.*;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.metrics.CoreMetric;
import software.amazon.awssdk.http.HttpMetric;
import software.amazon.awssdk.metrics.*;
import java.util.concurrent.atomic.AtomicLong;

@Component
public final class S3MetricPublisher implements MetricPublisher {
    private final AtomicLong max, leased, available, pending, updated;
    private final Timer acquire, call;
    private final Counter errors, retries, timeouts;

    public S3MetricPublisher(MeterRegistry registry) {
        Tags tags = Tags.of("pool", "s3");
        max = gauge(registry, tags, "max");
        leased = gauge(registry, tags, "leased");
        available = gauge(registry, tags, "available");
        pending = gauge(registry, tags, "pending");
        updated = gauge(registry, tags, "updated.seconds");
        acquire = registry.timer("ums.s3.acquire", tags);
        call = registry.timer("ums.s3.call", tags);
        errors = registry.counter("ums.s3.errors", tags);
        retries = registry.counter("ums.s3.retries", tags);
        timeouts = registry.counter("ums.s3.timeouts", tags);
    }

    private static AtomicLong gauge(MeterRegistry registry, Tags tags, String name) {
        AtomicLong value = new AtomicLong(-1);
        Gauge.builder("ums.s3.pool." + name, value, v -> v.get() < 0 ? Double.NaN : v.doubleValue())
                .tags(tags).register(registry);
        return value;
    }

    @Override
    public void publish(MetricCollection metrics) {
        metrics.metricValues(CoreMetric.API_CALL_SUCCESSFUL).forEach(ok -> {
            if (!ok) errors.increment();
        });
        metrics.metricValues(CoreMetric.API_CALL_DURATION).forEach(call::record);
        metrics.metricValues(CoreMetric.RETRY_COUNT).forEach(retries::increment);
        visit(metrics);
    }

    private void visit(MetricCollection metrics) {
        metrics.metricValues(HttpMetric.MAX_CONCURRENCY).forEach(max::set);
        metrics.metricValues(HttpMetric.LEASED_CONCURRENCY).forEach(value -> {
            leased.set(value);
            updated.set(System.currentTimeMillis() / 1000);
        });
        metrics.metricValues(HttpMetric.AVAILABLE_CONCURRENCY).forEach(available::set);
        metrics.metricValues(HttpMetric.PENDING_CONCURRENCY_ACQUIRES).forEach(pending::set);
        metrics.metricValues(HttpMetric.CONCURRENCY_ACQUIRE_DURATION).forEach(acquire::record);
        metrics.metricValues(CoreMetric.ERROR_TYPE).forEach(type -> {
            if (type.toLowerCase(java.util.Locale.ROOT).contains("timeout")) timeouts.increment();
        });
        metrics.children().forEach(this::visit);
    }

    @Override public void close() { }
}