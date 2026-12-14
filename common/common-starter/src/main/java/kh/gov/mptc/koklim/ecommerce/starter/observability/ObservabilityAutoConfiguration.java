package kh.gov.mptc.koklim.ecommerce.starter.observability;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.logback.appender.v1_0.OpenTelemetryAppender;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.PropertySource;

/**
 * Loaded automatically in every service that depends on common-starter
 * (registered in META-INF/spring/...AutoConfiguration.imports), so services
 * don't need to component-scan this package.
 *
 * <p>observability-defaults.properties holds the shared OTLP settings at the
 * lowest priority: any service can override a value in its own
 * application.yaml or with an environment variable (e.g. in Docker).
 */
// Runs after Boot has created the OpenTelemetry SDK bean, so the
// @ConditionalOnBean below can see it.
@AutoConfiguration(afterName = "org.springframework.boot.opentelemetry.autoconfigure.OpenTelemetrySdkAutoConfiguration")
@PropertySource("classpath:observability-defaults.properties")
public class ObservabilityAutoConfiguration {

    /**
     * The appender declared in logback-spring.xml starts before Spring, so it
     * has no SDK to send to until this connects it, once the app is ready.
     */
    @Bean
    @ConditionalOnBean(OpenTelemetry.class)
    ApplicationListener<ApplicationReadyEvent> openTelemetryAppenderInstaller(OpenTelemetry openTelemetry) {
        return event -> OpenTelemetryAppender.install(openTelemetry);
    }
}
