package com.fooddelivery.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class RequestResponseLoggingFilter extends
        AbstractGatewayFilterFactory<RequestResponseLoggingFilter.Config> {

    public RequestResponseLoggingFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            String requestId = exchange.getRequest().getId();
            String path = exchange.getRequest().getPath().value();

            log.info("Request ID: {} - Path: {}", requestId, path);

            return chain.filter(exchange)
                    .then(Mono.fromRunnable(() -> {
                        log.info("Response for Request ID: {}", requestId);
                    }));
        };
    }

    public static class Config {
        // Configuración personalizada si es necesaria
    }
}