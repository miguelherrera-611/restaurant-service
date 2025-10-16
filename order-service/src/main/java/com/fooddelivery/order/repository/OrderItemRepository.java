package com.fooddelivery.order.repository;

import com.fooddelivery.order.model.OrderItem;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface OrderItemRepository extends ReactiveCrudRepository<OrderItem, Long> {

    @Query("SELECT * FROM order_items WHERE order_id = :orderId")
    Flux<OrderItem> findByOrderId(Long orderId);

    @Query("DELETE FROM order_items WHERE order_id = :orderId")
    Mono<Void> deleteByOrderId(Long orderId);
}