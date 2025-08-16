package com.gradlemedium207.config.metrics;

import io.micrometer.core.instrument.Clock;
import io.micrometer.core.instrument.Meter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.binder.jvm.ClassLoaderMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.core.instrument.config.MeterFilter;
import io.micrometer.core.instrument.distribution.DistributionStatisticConfig;

import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * Configuration for application metrics and monitoring.
 * This class sets up a Prometheus metrics registry with appropriate filters,
 * JVM metrics, system metrics, and custom metrics for application monitoring.
 */
@Configuration
public class MetricsConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(MetricsConfiguration.class);

    private final Environment environment;

    public MetricsConfiguration(Environment environment) {
        this.environment = environment;
    }

    /**
     * Configure base meter registry with filters and common configurations.
     */
    @Bean
    public MeterRegistry meterRegistry(Clock clock) {
        PrometheusMeterRegistry registry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);

        // Add common tags to all metrics
        configureCommonTags(registry);

        // Configure filters for metrics to include/exclude
        registry.config().meterFilter(
                MeterFilter.denyUnless(id -> {
                    String name = id.getName();
                    return name.startsWith("http") || 
                           name.startsWith("jvm") || 
                           name.startsWith("process") ||
                           name.startsWith("system") ||
                           name.startsWith("app");
                })
        );

        // Add JVM and System metrics
        new JvmMemoryMetrics().bindTo(registry);
        new JvmGcMetrics().bindTo(registry);
        new JvmThreadMetrics().bindTo(registry);
        new ClassLoaderMetrics().bindTo(registry);
        new ProcessorMetrics().bindTo(registry);

        // Log about metrics setup
        logger.info("Configured metrics registry with filters and system metrics");

        return registry;
    }

    /**
     * Customizer for timer metrics with configurable distribution statistics.
     */
    @Bean
    public Consumer<MeterRegistry> timerCustomizer() {
        return registry -> registry.config().meterFilter(
                new MeterFilter() {
                    @Override
                    public DistributionStatisticConfig configure(Meter.Id id, DistributionStatisticConfig config) {
                        // Configure timers with appropriate percentiles
                        if (id.getName().startsWith("http.server.requests")) {
                            return DistributionStatisticConfig.builder()
                                    .percentiles(0.5, 0.95, 0.99) // Median, 95th, 99th percentiles
                                    .build()
                                    .merge(config);
                        }
                        return config;
                    }
                }
        );
    }

    /**
     * Filter to exclude unwanted metrics and reduce cardinality.
     */
    @Bean
    public MeterFilter metricsFilter() {
        return MeterFilter.deny(id -> {
            String name = id.getName();
            // Exclude noisy metrics or those with high cardinality
            return name.startsWith("jvm.classes.unloaded") || 
                   name.startsWith("jvm.buffer.count") ||
                   name.contains("unknown");
        });
    }

    /**
     * Add common tags to all metrics for better filtering and identification.
     */
    private void configureCommonTags(MeterRegistry registry) {
        List<Tag> commonTags = Arrays.asList(
            Tag.of("application", "gradlemedium207"),
            Tag.of("environment", environment.getActiveProfiles().length > 0 
                    ? environment.getActiveProfiles()[0] 
                    : "default"),
            Tag.of("host", getHostname())
        );
        
        registry.config().commonTags(commonTags);
    }

    /**
     * Get the hostname for instance identification in metrics.
     */
    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            logger.warn("Unable to determine hostname for metrics", e);
            return "unknown";
        }
    }
}