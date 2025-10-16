package com.fooddelivery.restaurant.service.impl;

import com.fooddelivery.restaurant.dto.RestaurantRequest;
import com.fooddelivery.restaurant.dto.RestaurantResponse;
import com.fooddelivery.restaurant.exception.RestaurantNotFoundException;
import com.fooddelivery.restaurant.model.Restaurant;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Override
    public Flux<RestaurantResponse> getAllRestaurants() {
        log.info("Obteniendo todos los restaurantes");
        return restaurantRepository.findAll()
                .map(this::mapToResponse)
                .doOnComplete(() -> log.info("Restaurantes obtenidos exitosamente"));
    }

    @Override
    public Mono<RestaurantResponse> getRestaurantById(Long id) {
        log.info("Obteniendo restaurante con ID: {}", id);
        return restaurantRepository.findById(id)
                .map(this::mapToResponse)
                .switchIfEmpty(Mono.error(new RestaurantNotFoundException("Restaurante no encontrado con ID: " + id)))
                .doOnSuccess(restaurant -> log.info("Restaurante encontrado: {}", restaurant.getName()));
    }

    @Override
    public Mono<RestaurantResponse> createRestaurant(RestaurantRequest request) {
        log.info("Creando nuevo restaurante: {}", request.getName());

        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .cuisineType(request.getCuisineType())
                .rating(request.getRating() != null ? request.getRating() : 0.0)
                .deliveryTimeMinutes(request.getDeliveryTimeMinutes())
                .isOpen(request.getIsOpen() != null ? request.getIsOpen() : true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return restaurantRepository.save(restaurant)
                .map(this::mapToResponse)
                .doOnSuccess(saved -> log.info("Restaurante creado con ID: {}", saved.getId()));
    }

    @Override
    public Mono<RestaurantResponse> updateRestaurant(Long id, RestaurantRequest request) {
        log.info("Actualizando restaurante con ID: {}", id);

        return restaurantRepository.findById(id)
                .switchIfEmpty(Mono.error(new RestaurantNotFoundException("Restaurante no encontrado con ID: " + id)))
                .flatMap(existingRestaurant -> {
                    existingRestaurant.setName(request.getName());
                    existingRestaurant.setAddress(request.getAddress());
                    existingRestaurant.setPhone(request.getPhone());
                    existingRestaurant.setCuisineType(request.getCuisineType());
                    existingRestaurant.setRating(request.getRating());
                    existingRestaurant.setDeliveryTimeMinutes(request.getDeliveryTimeMinutes());
                    existingRestaurant.setIsOpen(request.getIsOpen());
                    existingRestaurant.setUpdatedAt(LocalDateTime.now());

                    return restaurantRepository.save(existingRestaurant);
                })
                .map(this::mapToResponse)
                .doOnSuccess(updated -> log.info("Restaurante actualizado: {}", updated.getName()));
    }

    @Override
    public Mono<Void> deleteRestaurant(Long id) {
        log.info("Eliminando restaurante con ID: {}", id);

        return restaurantRepository.findById(id)
                .switchIfEmpty(Mono.error(new RestaurantNotFoundException("Restaurante no encontrado con ID: " + id)))
                .flatMap(restaurantRepository::delete)
                .doOnSuccess(unused -> log.info("Restaurante eliminado con ID: {}", id));
    }

    @Override
    public Flux<RestaurantResponse> getOpenRestaurants() {
        log.info("Obteniendo restaurantes abiertos");
        return restaurantRepository.findByIsOpenTrue()
                .map(this::mapToResponse);
    }

    @Override
    public Flux<RestaurantResponse> getRestaurantsByCuisineType(String cuisineType) {
        log.info("Obteniendo restaurantes por tipo de cocina: {}", cuisineType);
        return restaurantRepository.findByCuisineType(cuisineType)
                .map(this::mapToResponse);
    }

    private RestaurantResponse mapToResponse(Restaurant restaurant) {
        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .address(restaurant.getAddress())
                .phone(restaurant.getPhone())
                .cuisineType(restaurant.getCuisineType())
                .rating(restaurant.getRating())
                .deliveryTimeMinutes(restaurant.getDeliveryTimeMinutes())
                .isOpen(restaurant.getIsOpen())
                .createdAt(restaurant.getCreatedAt())
                .updatedAt(restaurant.getUpdatedAt())
                .build();
    }
}