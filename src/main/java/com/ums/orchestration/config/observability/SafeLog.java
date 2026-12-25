package com.ums.orchestration.config.observability;

import ch.qos.logback.classic.*;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.*;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.rolling.*;
import ch.qos.logback.core.util.FileSize;
import io.opentelemetry.api.trace.Span;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import jakarta.annotation.PreDestroy;
import java.time.Instant;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name="ums.telemetry.enabled", havingValue="true")
public class SafeLog {
    private final RollingFileAppender<ILoggingEvent> file = new RollingFileAppender<>();
    private final Logger root = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);

    public SafeLog(Environment env) {
        var context = root.getLoggerContext();
        var role = SafeTelemetry.role(env);
        var app = env.getRequiredProperty("spring.application.name");
        if (!app.matches("[a-zA-Z0-9_-]{1,64}")) throw new IllegalArgumentException("application name");
        var path = env.getRequiredProperty("ums.telemetry.logs") + "/" + app + "-" + role + "-" + ProcessHandle.current().pid();
        file.setContext(context);
        file.setName("UMS_SAFE_LOG");
        file.setFile(path + ".jsonl");
        var policy = new SizeAndTimeBasedRollingPolicy<ILoggingEvent>();
        policy.setContext(context);
        policy.setParent(file);
        policy.setFileNamePattern(path + ".%d{yyyy-MM-dd}.%i.gz");
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setMaxHistory(3);
        policy.setTotalSizeCap(FileSize.valueOf("60MB"));
        policy.start();
        file.setRollingPolicy(policy);
        var layout = new LayoutBase<ILoggingEvent>() {
            @Override public String doLayout(ILoggingEvent e) {
                var span = Span.current().getSpanContext();
                if (!span.isValid() && !e.getLevel().isGreaterOrEqual(Level.WARN)) return "";
                String event = e.getThrowableProxy() != null ? "exception" : "application";
                return "{\"time\":\"" + Instant.ofEpochMilli(e.getTimeStamp()) + "\",\"application\":\"" + app
                    + "\",\"process\":\"" + role + "\",\"level\":\"" + e.getLevel()
                    + "\",\"trace_id\":\"" + (span.isValid()?span.getTraceId():"")
                    + "\",\"span_id\":\"" + (span.isValid()?span.getSpanId():"")
                    + "\",\"event\":\"" + event + "\"}\n";
            }
        };
        layout.setContext(context);
        layout.start();
        var encoder = new LayoutWrappingEncoder<ILoggingEvent>();
        encoder.setContext(context);
        encoder.setLayout(layout);
        encoder.setCharset(java.nio.charset.StandardCharsets.UTF_8);
        encoder.start();
        file.setEncoder(encoder);
        file.start();
        root.addAppender(file);
    }

    @org.springframework.context.annotation.Bean
    io.opentelemetry.sdk.trace.SpanProcessor umsRequestLog() {
        return new io.opentelemetry.sdk.trace.SpanProcessor() {
            public boolean isStartRequired() { return false; }
            public boolean isEndRequired() { return true; }
            public void onStart(io.opentelemetry.context.Context parent, io.opentelemetry.sdk.trace.ReadWriteSpan span) {}
            public void onEnd(io.opentelemetry.sdk.trace.ReadableSpan span) {
                if (!span.getSpanContext().isSampled()) return;
                switch (span.getKind()) {
                    case SERVER, CONSUMER -> {
                        try (var scope = Span.wrap(span.getSpanContext()).makeCurrent()) {
                            LoggerFactory.getLogger(SafeLog.class).debug("UMS sampled request");
                        }
                    }
                    default -> { }
                }
            }
        };
    }

    @PreDestroy void close() {
        root.detachAppender(file);
        file.stop();
    }
}