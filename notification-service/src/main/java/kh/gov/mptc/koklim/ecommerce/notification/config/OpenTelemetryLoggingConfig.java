package kh.gov.mptc.koklim.ecommerce.notification.config;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The bridge from Logback to OpenTelemetry.
 *
 * <p>The OpenTelemetry appender in logback-spring.xml starts before Spring,
 * so it has no SDK to send to. Once the app is ready, this hands it the SDK
 * that Spring Boot created, and from then on log lines are exported too.
 */
@Configuration
public class OpenTelemetryLoggingConfig {

    @Bean
    ApplicationListener<ApplicationReadyEvent> openTelemetryAppenderInstaller(OpenTelemetry openTelemetry) {
        return event -> OpenTelemetryAppender.install(openTelemetry);
    }
}
