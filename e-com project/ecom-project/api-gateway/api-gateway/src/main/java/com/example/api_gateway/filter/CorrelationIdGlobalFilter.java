package com.example.api_gateway.filter;

import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {

    private static final String CORRELATION_ID = "X-Correlation-Id";
    private static final String MDC_KEY = "correlationId";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange,
                             org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {

        HttpHeaders headers = exchange.getRequest().getHeaders();

        String correlationId =
                headers.getFirst(CORRELATION_ID) != null
                        ? headers.getFirst(CORRELATION_ID)
                        : UUID.randomUUID().toString();

        final String finalCorrelationId = correlationId;

        ServerWebExchange modifiedExchange = exchange.mutate()
                .request(builder -> builder.header(CORRELATION_ID, finalCorrelationId))
                .build();

        return chain.filter(modifiedExchange)
                .contextWrite(ctx -> ctx.put(MDC_KEY, finalCorrelationId))
                .doOnEach(signal -> {
                    if (signal.isOnNext() || signal.isOnComplete()) {
                        MDC.put(MDC_KEY, finalCorrelationId);
                    }
                })
                .doFinally(signalType -> MDC.clear());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
