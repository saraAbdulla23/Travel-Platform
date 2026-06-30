package com.recommendation_service.security;

import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdWebFilter implements WebFilter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String MDC_KEY = "correlationId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        // 1️⃣ Get or generate correlation ID
        String correlationId = exchange.getRequest()
                .getHeaders()
                .getFirst(CORRELATION_ID_HEADER);

        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        // 2️⃣ Add to response headers for traceability
        exchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, correlationId);

        // 3️⃣ Put in MDC for logging
        final String finalCorrelationId = correlationId;
        MDC.put(MDC_KEY, finalCorrelationId);

        return chain.filter(exchange)
                .doFinally(signalType -> MDC.clear());
    }
}