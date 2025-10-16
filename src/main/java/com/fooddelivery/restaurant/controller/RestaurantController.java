package com.fooddelivery.restaurant.controller;

import com.fooddelivery.restaurant.dto.RestaurantRequest;
import com.fooddelivery.restaurant.dto.RestaurantResponse;
import com.fooddelivery.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping
    public Flux<RestaurantResponse> getAllRestaurants() {
        log.info("GET /api/restaurants - Listar todos los restaurantes");
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<RestaurantResponse>> getRestaurantById(@PathVariable Long id) {
        log.info("GET /api/restaurants/{} - Obtener restaurante por ID", id);
        return restaurantService.getRestaurantById(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping
    public Mono<ResponseEntity<RestaurantResponse>> createRestaurant(
            @Valid @RequestBody RestaurantRequest request) {
        log.info("POST /api/restaurants - Crear nuevo restaurante");
        return restaurantService.createRestaurant(request)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created));
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<RestaurantResponse>> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody RestaurantRequest request) {
        log.info("PUT /api/restaurants/{} - Actualizar restaurante", id);
        return restaurantService.updateRestaurant(id, request)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteRestaurant(@PathVariable Long id) {
        log.info("DELETE /api/restaurants/{} - Eliminar restaurante", id);
        return restaurantService.deleteRestaurant(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }

    @GetMapping("/open")
    public Flux<RestaurantResponse> getOpenRestaurants() {
        log.info("GET /api/restaurants/open - Obtener restaurantes abiertos");
        return restaurantService.getOpenRestaurants();
    }

    @GetMapping("/cuisine/{cuisineType}")
    public Flux<RestaurantResponse> getRestaurantsByCuisineType(@PathVariable String cuisineType) {
        log.info("GET /api/restaurants/cuisine/{} - Obtener restaurantes por tipo de cocina", cuisineType);
        return restaurantService.getRestaurantsByCuisineType(cuisineType);
    }
}