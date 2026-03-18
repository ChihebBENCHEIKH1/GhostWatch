package com.ghostwatch.incident.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public Counter incidentCreatedCounter(MeterRegistry registry) {
        return Counter.builder("incidents.created.total")
                .description("Total incidents created")
                .register(registry);
    }

    @Bean
    public Counter incidentResolvedCounter(MeterRegistry registry) {
        return Counter.builder("incidents.resolved.total")
                .description("Total incidents resolved")
                .register(registry);
    }

    @Bean
    public Counter slaBreachCounter(MeterRegistry registry) {
        return Counter.builder("incidents.sla.breaches.total")
                .description("Total SLA breaches detected")
                .register(registry);
    }

    @Bean
    public Timer incidentResolutionTimer(MeterRegistry registry) {
        return Timer.builder("incidents.resolution.time")
                .description("Time to resolve incidents")
                .publishPercentiles(0.5, 0.9, 0.95, 0.99)
                .register(registry);
    }
}
