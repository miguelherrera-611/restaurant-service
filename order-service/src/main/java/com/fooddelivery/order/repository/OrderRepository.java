package com.fooddelivery.order.repository;

import com.fooddelivery.order.model.Order;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface OrderRepository extends ReactiveCrudRepository<Order, Long> {

    @Query("SELECT * FROM orders WHERE restaurant_id = :restaurantId ORDER BY created_at DESC")
    Flux<Order> findByRestaurantId(Long restaurantId);

    @Query("SELECT * FROM orders WHERE customer_phone = :customerPhone ORDER BY created_at DESC")
    Flux<Order> findByCustomerPhone(String customerPhone);

    @Query("SELECT * FROM orders WHERE status = :status ORDER BY created_at DESC")
    Flux<Order> findByStatus(String status);
}