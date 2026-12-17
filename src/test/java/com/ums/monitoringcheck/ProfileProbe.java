package com.ums.monitoringcheck;

import com.ums.orchestration.config.executor.*;
import com.ums.orchestration.config.monitoring.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.endpoint.EndpointAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.endpoint.web.WebEndpointAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.metrics.*;
import org.springframework.boot.actuate.autoconfigure.metrics.export.prometheus.PrometheusMetricsExportAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.metrics.task.TaskExecutorMetricsAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.observation.ObservationAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.observation.web.servlet.WebMvcObservationAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.web.server.ManagementContextAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.*;
import org.springframework.context.annotation.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

/** Local profile wiring check. No application scan, message listeners or external clients. */
@Configuration(proxyBeanMethods = false)
@Import({PoolMonitoring.class, NonWebPrometheusConfiguration.class, S3MetricPublisher.class,
        SendRequestExecutorConfig.class, TargetUploadReadExecutorConfig.class,
        TargetGroupUploadExecutorConfig.class, TargetUploadRequestExecutorConfig.class, ProfileProbe.Probe.class})
@ImportAutoConfiguration({
        MetricsAutoConfiguration.class, CompositeMeterRegistryAutoConfiguration.class,
        PrometheusMetricsExportAutoConfiguration.class, JvmMetricsAutoConfiguration.class,
        SystemMetricsAutoConfiguration.class, TaskExecutorMetricsAutoConfiguration.class,
        ObservationAutoConfiguration.class, WebMvcObservationAutoConfiguration.class,
        ServletWebServerFactoryAutoConfiguration.class, DispatcherServletAutoConfiguration.class,
        JacksonAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class,
        WebMvcAutoConfiguration.class, EndpointAutoConfiguration.class,
        WebEndpointAutoConfiguration.class, ManagementContextAutoConfiguration.class
})
public class ProfileProbe {
    @RestController
    @Profile("api")
    static class Probe {
        @GetMapping("/monitoring-check")
        String ping() { return "ok"; }
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !Set.of("api", "upload-consumer", "result-consumer", "scheduler").contains(args[0]))
            throw new IllegalArgumentException("Expected a single role");
        System.setProperty("spring.cloud.bootstrap.enabled", "false");
        System.setProperty("spring.cloud.config.enabled", "false");
        System.setProperty("spring.cloud.config.import-check.enabled", "false");
        System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication app = new SpringApplication(ProfileProbe.class);
        app.setDefaultProperties(Map.of("spring.config.name", "application,bootstrap"));
        try (var context = app.run("--spring.profiles.active=" + args[0],
                "--server.address=127.0.0.1", "--management.metrics.tags.verification=isolated")) {
            System.out.println("READY " + args[0] + " " + context.getClass().getSimpleName());
            Thread.sleep(Long.getLong("probe.seconds", 120L) * 1000L);
        }
    }
}