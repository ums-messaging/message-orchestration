package com.ums.orchestration.config.monitoring;

import com.sun.net.httpserver.HttpServer;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnNotWebApplication;
import org.springframework.context.annotation.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/** Only non-web workers need a transport for the existing Prometheus registry. */
@Configuration(proxyBeanMethods = false)
@ConditionalOnNotWebApplication
@Profile({"upload-consumer", "result-consumer", "scheduler"})
public class NonWebPrometheusConfiguration {
    @Bean(destroyMethod = "stop")
    LocalServer nonWebPrometheusServer(
            PrometheusMeterRegistry registry,
            @Value("${ums.monitoring.port}") int port,
            @Value("${ums.monitoring.bind-address:127.0.0.1}") String bindAddress) throws IOException {
        return new LocalServer(registry, bindAddress, port);
    }

    static final class LocalServer {
        final HttpServer server;
        static final String PATH = "/actuator/prometheus";

        LocalServer(PrometheusMeterRegistry registry, String bindAddress, int port) throws IOException {
            server = HttpServer.create(new InetSocketAddress(bindAddress, port), 8);
            server.createContext(PATH, exchange -> {
                try (exchange) {
                    if (!PATH.equals(exchange.getRequestURI().getPath())) {
                        exchange.sendResponseHeaders(404, -1);
                        return;
                    }
                    if (!"GET".equals(exchange.getRequestMethod())) {
                        exchange.sendResponseHeaders(405, -1);
                        return;
                    }
                    byte[] data = registry.scrape().getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type", "text/plain; version=0.0.4; charset=utf-8");
                    exchange.sendResponseHeaders(200, data.length);
                    exchange.getResponseBody().write(data);
                }
            });
            server.start();
        }

        public void stop() { server.stop(0); }
    }
}
