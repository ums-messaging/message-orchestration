package com.ums.orchestration.config.observability;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.common.AttributesBuilder;
import io.opentelemetry.api.trace.SpanContext;
import io.opentelemetry.api.trace.TraceState;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.resources.Resource;
import io.opentelemetry.sdk.trace.data.*;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "ums.telemetry.enabled", havingValue = "true")
public class SafeTelemetry {
    private static final Set<String> ROLES = Set.of("api", "upload-consumer", "result-consumer", "scheduler");
    static String role(Environment env) {
        String app = env.getRequiredProperty("spring.application.name");
        if (app.equals("gateway-server")) return "gateway";
        if (app.equals("email-message-service")) return "email-service";
        return java.util.Arrays.stream(env.getActiveProfiles()).filter(ROLES::contains).findFirst().orElse("local");
    }

    @Bean
    SpanExporter umsSpanExporter(Environment env) {
        String app = env.getRequiredProperty("spring.application.name");
        String role = role(env);
        int port = env.getRequiredProperty("ums.telemetry.otlp-port", Integer.class);
        String host = env.getProperty("ums.telemetry.otlp-host", "127.0.0.1").trim();
        if (host.isEmpty()) host = "127.0.0.1";
        String service = app.equals("message-orchestration") ? app + "-" + role : app;
        String instanceId = env.getProperty("ums.telemetry.instance-id", "").trim();
        if (instanceId.isEmpty()) instanceId = role + "-" + ProcessHandle.current().pid();
        AttributesBuilder resourceAttributes = Attributes.builder()
                .put("service.name", service).put("service.namespace", "ums")
                .put("ums.application", app).put("ums.process", role)
                .put("ums.service.role", role)
                .put("deployment.environment.name", env.getProperty("ums.telemetry.environment", "local"))
                .put("service.instance.id", instanceId);
        addResourceAttribute(resourceAttributes, "host.name", env.getProperty("ums.telemetry.host-name", ""));
        addResourceAttribute(resourceAttributes, "ec2.instance.id", env.getProperty("ums.telemetry.ec2-instance-id", ""));
        addResourceAttribute(resourceAttributes, "container.name", env.getProperty("ums.telemetry.container-name", ""));
        Resource resource = Resource.create(resourceAttributes.build());
        var sender = OtlpHttpSpanExporter.builder().setEndpoint("http://" + host + ":" + port + "/v1/traces")
                .setTimeout(Duration.ofSeconds(3)).build();
        return new SpanExporter() {
            public CompletableResultCode export(Collection<SpanData> spans) {
                return sender.export(spans.stream().<SpanData>map(s -> new SafeSpan(s, resource)).toList());
            }
            public CompletableResultCode flush() { return sender.flush(); }
            public CompletableResultCode shutdown() { return sender.shutdown(); }
        };
    }

    private static void addResourceAttribute(AttributesBuilder attributes, String key, String value) {
        if (value != null && !value.isBlank()) attributes.put(key, value.trim());
    }

    // Do not forward raw HTTP targets, headers, messages, SQL, stack traces or exception descriptions.
    static final class SafeSpan extends DelegatingSpanData {
        private static final Set<String> OPERATIONS = Set.of("s3.get", "s3.read", "s3.download", "excel.parse",
                "db.batch.update", "db.query", "db.connection.acquire", "jpa.repository", "transaction.begin",
                "transaction.commit", "transaction.rollback", "send.request.create", "send.request.lookup", "upload.process",
                "email.process", "redis.command", "async.work", "probe.root", "http.client.requests",
                "http.server.requests", "gateway.route", "kafka.publish", "kafka.consume");
        private static final Set<String> ROUTES = Set.of("/api/v1/send-requests", "/api/v1/send-requests/upload",
                "/api/v1/messages", "/api/v1/templates", "/actuator/metrics", "/actuator/health");
        private final Resource resource;
        private final Attributes allowed;
        private final String operation;

        SafeSpan(SpanData source, Resource resource) {
            super(source);
            this.resource = resource;
            var builder = Attributes.builder();
            for (String key : List.of("method", "http.method", "http.request.method", "status", "http.status_code",
                    "http.response.status_code", "outcome", "uri", "http.route", "messaging.system")) {
                String value = source.getAttributes().get(AttributeKey.stringKey(key));
                if (value != null && (ROUTES.contains(value) || value.matches("GET|HEAD|OPTIONS|PUT|PATCH|POST|DELETE|[1-5][0-9]{2}|SUCCESS|SERVER_ERROR|CLIENT_ERROR|kafka"))) {
                    builder.put(key, value);
                }
            }
            String className = source.getAttributes()
                    .get(AttributeKey.stringKey("code.namespace"));

            String methodName = source.getAttributes()
                    .get(AttributeKey.stringKey("code.function"));
            String operationName = source.getAttributes().get(AttributeKey.stringKey("ums.operation"));
            String requestId = source.getAttributes().get(AttributeKey.stringKey("ums.send.request.id"));

            if (className != null
                    && className.matches("[a-zA-Z_$][a-zA-Z0-9_.$]{0,249}")
                    && methodName != null
                    && methodName.matches("[a-zA-Z_$][a-zA-Z0-9_$]{0,127}")) {

                builder.put("code.namespace", className);
                builder.put("code.function", methodName);
                if (operationName != null && OPERATIONS.contains(operationName)) builder.put("ums.operation", operationName);
                if (requestId != null && requestId.matches("[A-Za-z0-9_-]{1,64}")) builder.put("ums.send.request.id", requestId);
            }
            this.allowed = builder.build();
            String name = source.getName();
            this.operation = className != null && className.matches("[a-zA-Z_$][a-zA-Z0-9_.$]{0,249}")
                    && methodName != null && methodName.matches("[a-zA-Z_$][a-zA-Z0-9_$]{0,127}")
                    ? className + "." + methodName : OPERATIONS.contains(name) ? name : switch (source.getKind()) {
                case PRODUCER -> "kafka.publish";
                case CONSUMER -> "kafka.consume";
                case SERVER -> "http.server.requests";
                case CLIENT -> "http.client.requests";
                default -> "internal";
            };
        }
        public String getName() { return operation; }
        public Resource getResource() { return resource; }
        public Attributes getAttributes() { return allowed; }
        public List<EventData> getEvents() { return List.of(); }
        public List<LinkData> getLinks() { return List.of(); }
        public int getTotalAttributeCount() { return allowed.size(); }
        public int getTotalRecordedEvents() { return 0; }
        public int getTotalRecordedLinks() { return 0; }
        public StatusData getStatus() { return StatusData.create(super.getStatus().getStatusCode(), ""); }
        public SpanContext getSpanContext() { return safe(super.getSpanContext()); }
        public SpanContext getParentSpanContext() { return safe(super.getParentSpanContext()); }
        private static SpanContext safe(SpanContext c) {
            return SpanContext.create(c.getTraceId(), c.getSpanId(), c.getTraceFlags(), TraceState.getDefault());
        }
    }
}
