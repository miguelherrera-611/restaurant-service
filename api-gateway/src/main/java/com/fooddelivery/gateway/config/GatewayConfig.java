package com.fooddelivery.gateway.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Slf4j
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        log.info("Configurando rutas del API Gateway");

        return builder.routes()
                // Ruta para Restaurant-Service
                .route("restaurant-service", r -> r
                        .path("/api/restaurants/**")
                        .filters(f -> f
                                .addRequestHeader("X-Gateway-Request", "API-Gateway")
                                .addResponseHeader("X-Gateway-Response", "API-Gateway")
                                .retry(config -> config
                                        .setRetries(3)
                                        .setMethods(org.springframework.http.HttpMethod.GET)
                                        .setBackoff(
                                                Duration.ofMillis(100),  // firstBackoff
                                                Duration.ofMillis(1000), // maxBackoff
                                                2,                        // factor
                                                false                     // basedOnPreviousValue
                                        )
                                )
                        )
                        .uri("http://localhost:8081")
                )

                // Ruta para Order-Service
                .route("order-service", r -> r
                        .path("/api/orders/**")
                        .filters(f -> f
                                .addRequestHeader("X-Gateway-Request", "API-Gateway")
                                .addResponseHeader("X-Gateway-Response", "API-Gateway")
                                .retry(config -> config
                                        .setRetries(3)
                                        .setMethods(org.springframework.http.HttpMethod.GET)
                                        .setBackoff(
                                                Duration.ofMillis(100),  // firstBackoff
                                                Duration.ofMillis(1000), // maxBackoff
                                                2,                        // factor
                                                false                     // basedOnPreviousValue
                                        )
                                )
                        )
                        .uri("http://localhost:8082")
                )

                .build();
    }
}