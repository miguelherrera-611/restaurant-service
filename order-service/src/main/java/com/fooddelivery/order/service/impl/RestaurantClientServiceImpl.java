package com.fooddelivery.order.service.impl;

import com.fooddelivery.order.dto.RestaurantDTO;
import com.fooddelivery.order.exception.RestaurantNotAvailableException;
import com.fooddelivery.order.service.RestaurantClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class RestaurantClientServiceImpl implements RestaurantClientService {

    private final WebClient webClient;

    @Override
    public Mono<RestaurantDTO> getRestaurantById(Long restaurantId) {
        log.info("Consultando restaurante con ID: {} desde Restaurant-Service", restaurantId);

        return webClient.get()
                .uri("/api/restaurants/{id}", restaurantId)
                .retrieve()
                .bodyToMono(RestaurantDTO.class)
                .doOnSuccess(restaurant -> log.info("Restaurante obtenido: {}", restaurant.getName()))
                .doOnError(error -> log.error("Error al consultar restaurante: {}", error.getMessage()))
                .onErrorResume(error -> Mono.error(
                        new RestaurantNotAvailableException("No se pudo obtener información del restaurante con ID: " + restaurantId)
                ));
    }

    @Override
    public Mono<Boolean> isRestaurantAvailable(Long restaurantId) {
        log.info("Verificando disponibilidad del restaurante ID: {}", restaurantId);

        return getRestaurantById(restaurantId)
                .map(restaurant -> {
                    if (restaurant.getIsOpen() == null || !restaurant.getIsOpen()) {
                        log.warn("Restaurante {} está cerrado", restaurant.getName());
                        return false;
                    }
                    log.info("Restaurante {} está disponible", restaurant.getName());
                    return true;
                })
                .defaultIfEmpty(false);
    }
}