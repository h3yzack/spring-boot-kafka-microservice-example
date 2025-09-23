package com.zack.example.notification.gw.config;

import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.aop.ObservedAspect;
import io.micrometer.tracing.Tracer;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

@Slf4j
@Configuration
public class TracingConfiguration {

    @Bean
    public ObservedAspect observedAspect(ObservationRegistry observationRegistry) {
        return new ObservedAspect(observationRegistry);
    }

    @Bean
    @Order(1)
    public WebFilter requestLoggingFilter() {
        return (ServerWebExchange exchange, WebFilterChain chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            
            // Log all incoming requests
            log.info("{} {} from {} - Headers: {}", 
                request.getMethod(), 
                request.getURI(), 
                request.getRemoteAddress(), 
                request.getHeaders().toSingleValueMap());
            
            return chain.filter(exchange)
                .doOnSuccess(aVoid -> {
                    // Log successful response
                    log.info("{} {} completed with status: {}", 
                        request.getMethod(),
                        request.getURI(), 
                        exchange.getResponse().getStatusCode());
                })
                .doOnError(error -> {
                    // Log error response
                    log.error("{} {} failed with error: {}", 
                        request.getMethod(),
                        request.getURI(), 
                        error.getMessage());
                });
        };
    }

    @Bean
    @Order(2)
    public WebFilter mdcWebFilter(Tracer tracer) {
        return (ServerWebExchange exchange, WebFilterChain chain) -> {
            return chain.filter(exchange)
                .doOnEach(signal -> {
                    if (tracer.currentSpan() != null) {
                        String traceId = tracer.currentSpan().context().traceId();
                        String spanId = tracer.currentSpan().context().spanId();
                        MDC.put("traceId", traceId);
                        MDC.put("spanId", spanId);
                    }
                })
                .doFinally(signalType -> MDC.clear());
        };
    }
}
