package com.ums.orchestration;

import com.ums.orchestration.config.monitoring.NonWebPrometheusConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.metrics.MetricsEndpoint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("api")
class MessageOrchestrationApplicationTests {
//    @Test
//    void onlyActuatorOwnsMetricsEndpoint(@Autowired ApplicationContext context) {
//        assertThat(context.getBean("metricsEndpoint")).isInstanceOf(MetricsEndpoint.class);
//        assertThat(context.getBeansOfType(NonWebPrometheusConfiguration.class)).isEmpty();
//        assertThat(context.containsBean("nonWebPrometheusServer")).isFalse();
//    }
}