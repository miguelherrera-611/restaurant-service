package com.fooddelivery.order.service;

import com.fooddelivery.order.dto.RestaurantDTO;
import reactor.core.publisher.Mono;

public interface RestaurantClientService {

    Mono<RestaurantDTO> getRestaurantById(Long restaurantId);

    Mono<Boolean> isRestaurantAvailable(Long restaurantId);
}