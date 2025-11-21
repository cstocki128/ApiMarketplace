package com.hackerrank.sample.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Observability para tracing distribuido con Zipkin
 */
@Configuration
public class ObservabilityConfig {

    /**
     * Habilita el aspecto de observación para @NewSpan y otras anotaciones
     */
    @Bean
    public ObservedAspect observedAspect(ObservationRegistry observationRegistry) {
        return new ObservedAspect(observationRegistry);
    }
}
