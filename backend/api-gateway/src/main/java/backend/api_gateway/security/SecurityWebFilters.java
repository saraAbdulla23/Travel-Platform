package backend.api_gateway.security;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import backend.api_gateway.service.JwtService;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityWebFilters implements WebFilter {

    private static final Logger logger = LoggerFactory.getLogger(SecurityWebFilters.class);
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String MDC_KEY = "correlationId";

    private final JwtService jwtService;

    public SecurityWebFilters(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        long startTime = System.currentTimeMillis();
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();

        // 1️⃣ Get or generate correlation ID
        String correlationId = exchange.getRequest()
                .getHeaders()
                .getFirst(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        // Add correlation ID to response
        exchange.getResponse().getHeaders().add(CORRELATION_ID_HEADER, correlationId);

        final String finalCorrelationId = correlationId;

        return Mono.deferContextual(ctx -> {

            // Put correlationId in MDC for logging
            MDC.put(MDC_KEY, finalCorrelationId);
            logger.info("Incoming request: method={}, path={}", method, path);

            // 2️⃣ Handle PUBLIC endpoints (OPTIONS, /auth)
            if (method.equals("OPTIONS") || path.startsWith("/auth")) {
                return chain.filter(exchange)
                        .doFinally(signal -> {
                            MDC.put(MDC_KEY, finalCorrelationId);
                            logCompletion(method, path, startTime, "PUBLIC");
                            MDC.clear();
                        });
            }

            // 3️⃣ Extract Authorization header
            String authHeader = exchange.getRequest().getHeaders()
                    .getFirst(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                logger.warn("Missing or invalid Authorization header: path={}", path);
                return chain.filter(exchange)
                        .doFinally(signal -> {
                            MDC.put(MDC_KEY, finalCorrelationId);
                            logCompletion(method, path, startTime, "NO_AUTH");
                            MDC.clear();
                        });
            }

            String token = authHeader.substring(7);

            if (!jwtService.validateToken(token)) {
                logger.warn("Invalid JWT token: path={}", path);
                return chain.filter(exchange)
                        .doFinally(signal -> {
                            MDC.put(MDC_KEY, finalCorrelationId);
                            logCompletion(method, path, startTime, "INVALID_TOKEN");
                            MDC.clear();
                        });
            }

            String email = jwtService.getEmailFromToken(token);
            String role = jwtService.getRoleFromToken(token);

            logger.info("Authenticated user: email={}, role={}, path={}", email, role, path);

            var authentication = new UsernamePasswordAuthenticationToken(
                    email,
                    null,
                    List.of(new SimpleGrantedAuthority(role))
            );

            // 4️⃣ Continue chain with authentication and MDC propagation
            return chain.filter(exchange)
                    .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication)
                            .put(MDC_KEY, finalCorrelationId))
                    .doFinally(signal -> {
                        MDC.put(MDC_KEY, finalCorrelationId);
                        logCompletion(method, path, startTime, "SUCCESS");
                        MDC.clear();
                    });
        }).contextWrite(ctx -> ctx.put(MDC_KEY, finalCorrelationId));
    }

    private void logCompletion(String method, String path, long startTime, String status) {
        long duration = System.currentTimeMillis() - startTime;
        logger.info("Request completed: method={}, path={}, status={}, durationMs={}",
                method, path, status, duration);
    }
}