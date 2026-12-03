package com.example.scheduler.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class ResilienceEventLoggingConfig {
    @Bean
    ApplicationRunner resilienceEventLogger(RetryRegistry retries, CircuitBreakerRegistry breakers) {
        return args -> {
            retries.retry("catalog").getEventPublisher().onRetry(event ->
                    log.warn("Catalog retry attempt {} after {}", event.getNumberOfRetryAttempts(), event.getLastThrowable().toString()));
            breakers.circuitBreaker("catalog").getEventPublisher().onStateTransition(event ->
                    log.warn("Catalog circuit breaker state changed: {}", event.getStateTransition()));
        };
    }
}
