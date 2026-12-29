package com.ums.orchestration.config.monitoring;

import io.micrometer.prometheusmetrics.*;
import org.junit.jupiter.api.Test;
import java.net.URI;
import java.net.http.*;
import static org.assertj.core.api.Assertions.assertThat;

class EndpointMetricsTest {
//    @Test void loopbackScrape() throws Exception {
//        var registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
//        registry.counter("test.requests").increment();
//        var endpoint = new NonWebPrometheusConfiguration.LocalServer(registry, 0);
//        try {
//            var url = "http://127.0.0.1:" + endpoint.server.getAddress().getPort();
//            var client = HttpClient.newHttpClient();
//            var response = client.send(HttpRequest.newBuilder(URI.create(url + "/actuator/prometheus")).GET().build(),
//                    HttpResponse.BodyHandlers.ofString());
//            assertThat(response.statusCode()).isEqualTo(200);
//            assertThat(response.body()).contains("test_requests_total 1.0");
//            assertThat(client.send(HttpRequest.newBuilder(URI.create(url + "/actuator/env")).GET().build(),
//                    HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(404);
//        } finally { endpoint.stop(); }
//    }
}