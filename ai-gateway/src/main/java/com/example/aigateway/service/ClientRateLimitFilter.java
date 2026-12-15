package com.example.aigateway.service;

import com.example.aigateway.config.AiGatewayProperties;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ClientRateLimitFilter implements WebFilter {

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final AiGatewayProperties.RateLimit properties;
    private final long windowNanos;
    private final AtomicLong requestCount = new AtomicLong();

    public ClientRateLimitFilter(AiGatewayProperties properties) {
        this.properties = properties.rateLimit();
        this.windowNanos = this.properties.window().toNanos();
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String client = exchange.getRequest().getRemoteAddress() == null
                ? "unknown" : exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        long now = System.nanoTime();
        AtomicBoolean allowed = new AtomicBoolean();
        windows.compute(client, (key, current) -> {
            if (current == null || now - current.startedAtNanos >= windowNanos) {
                allowed.set(true);
                return new Window(now, 1);
            }
            if (current.requests < properties.maxRequests()) {
                current.requests++;
                allowed.set(true);
            }
            return current;
        });
        if (requestCount.incrementAndGet() % 1024 == 0) {
            windows.entrySet().removeIf(entry -> now - entry.getValue().startedAtNanos >= windowNanos);
        }
        if (allowed.get()) {
            return chain.filter(exchange);
        }

        Duration retryAfter = Duration.ofNanos(Math.max(0,
                windowNanos - (now - windows.get(client).startedAtNanos)));
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        exchange.getResponse().getHeaders().set("Retry-After",
                Long.toString(Math.max(1, retryAfter.toSeconds())));
        byte[] body = """
                {"code":"rate_limited","message":"Request rate limit exceeded.","retryable":true}
                """.getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(Mono.just(
                exchange.getResponse().bufferFactory().wrap(body)));
    }

    private static final class Window {
        private final long startedAtNanos;
        private int requests;

        private Window(long startedAtNanos, int requests) {
            this.startedAtNanos = startedAtNanos;
            this.requests = requests;
        }
    }
}
