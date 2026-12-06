package com.eazybytes.gatewayserver.filters;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeUnit;

// Run before route filters such as RequestRateLimiter, so requests they reject (e.g. 429)
// are still logged and timed. Right after TraceIdResponseFilter.
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
@Component
public class RequestLoggingFilter implements GlobalFilter {
    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long startNanos = System.nanoTime();
        // Log the path only: the query string can carry customer data such as mobile numbers.
        logger.info("Routing request {} {}", exchange.getRequest().getMethod(), exchange.getRequest().getPath());
        return chain.filter(exchange).doFinally(signalType -> {
            long durationMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
            logger.info("Completed request {} {} with status {} in {} ms ({})", exchange.getRequest().getMethod(),
                    exchange.getRequest().getPath(), exchange.getResponse().getStatusCode(), durationMillis, signalType);
        });
    }
}
