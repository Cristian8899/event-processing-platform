package com.crist.platform.apigateway.filter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RateLimitFilter implements GlobalFilter, Ordered {

    private final ReactiveStringRedisTemplate redisTemplate;

    @Value("${rate-limit.window-seconds}")
    private long windowSeconds;

    @Value("${rate-limit.max-requests}")
    private long maxRequests;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        if (path.startsWith("/actuator")) {
            return chain.filter(exchange);
        }

        String clientIp = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (clientIp == null || clientIp.isBlank()) {
            clientIp = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
        }

        String key = "rate-limit:" + clientIp;

        return redisTemplate.opsForValue().increment(key)
                .flatMap(count -> {
                    Mono<Boolean> expireMono = count == 1
                            ? redisTemplate.expire(key, Duration.ofSeconds(windowSeconds))
                            : Mono.just(true);

                    return expireMono.then(
                            redisTemplate.getExpire(key)
                                    .flatMap(ttl -> {
                                        exchange.getResponse().getHeaders().add("X-RateLimit-Limit", String.valueOf(maxRequests));
                                        exchange.getResponse().getHeaders().add("X-RateLimit-Remaining", String.valueOf(Math.max(0, maxRequests - count)));
                                        exchange.getResponse().getHeaders().add("X-RateLimit-Reset", String.valueOf(ttl.getSeconds()));

                                        if (count > maxRequests) {
                                            exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
                                            return exchange.getResponse().writeWith(
                                                    Mono.just(exchange.getResponse()
                                                            .bufferFactory()
                                                            .wrap(("{\"message\":\"Too many requests\"}").getBytes()))
                                            );
                                        }

                                        return chain.filter(exchange);
                                    })
                    );
                });
    }

    @Override
    public int getOrder() {
        return 0;
    }
}