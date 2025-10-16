package com.fooddelivery.restaurant.repository;

import com.fooddelivery.restaurant.model.Restaurant;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface RestaurantRepository extends ReactiveCrudRepository<Restaurant, Long> {

    Flux<Restaurant> findByIsOpenTrue();

    @Query("SELECT * FROM restaurants WHERE cuisine_type = :cuisineType")
    Flux<Restaurant> findByCuisineType(String cuisineType);

    @Query("SELECT * FROM restaurants WHERE rating >= :minRating ORDER BY rating DESC")
    Flux<Restaurant> findByRatingGreaterThanEqual(Double minRating);
}