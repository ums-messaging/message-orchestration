package com.ums.orchestration.config.monitoring;

import io.micrometer.prometheusmetrics.*;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.metrics.MetricCollector;
import software.amazon.awssdk.http.HttpMetric;
import software.amazon.awssdk.core.metrics.CoreMetric;
import static org.assertj.core.api.Assertions.assertThat;

class PoolMetricsTest {
//    @Test
    void nestedSnapshot() {
        var registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
        var publisher = new S3MetricPublisher(registry);
        var request = MetricCollector.create("ApiCall");
        request.reportMetric(CoreMetric.API_CALL_SUCCESSFUL, false);
        var http = request.createChild("HttpClient");
        http.reportMetric(HttpMetric.LEASED_CONCURRENCY, 3);
        http.reportMetric(HttpMetric.MAX_CONCURRENCY, 12);
        http.reportMetric(HttpMetric.CONCURRENCY_ACQUIRE_DURATION, java.time.Duration.ofMillis(12));
        publisher.publish(request.collect());
        assertThat(registry.scrape()).contains("ums_s3_pool_leased{pool=\"s3\"} 3.0",
                "ums_s3_pool_max{pool=\"s3\"} 12.0", "ums_s3_acquire_seconds_count", "ums_s3_errors_total");
    }
}