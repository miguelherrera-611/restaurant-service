package com.fooddelivery.restaurant.service;

import com.fooddelivery.restaurant.dto.RestaurantRequest;
import com.fooddelivery.restaurant.dto.RestaurantResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RestaurantService {

    Flux<RestaurantResponse> getAllRestaurants();

    Mono<RestaurantResponse> getRestaurantById(Long id);

    Mono<RestaurantResponse> createRestaurant(RestaurantRequest request);

    Mono<RestaurantResponse> updateRestaurant(Long id, RestaurantRequest request);

    Mono<Void> deleteRestaurant(Long id);

    Flux<RestaurantResponse> getOpenRestaurants();

    Flux<RestaurantResponse> getRestaurantsByCuisineType(String cuisineType);
}