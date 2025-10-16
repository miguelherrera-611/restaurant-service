package com.fooddelivery.order.service;

import com.fooddelivery.order.dto.OrderRequest;
import com.fooddelivery.order.dto.OrderResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface OrderService {

    Flux<OrderResponse> getAllOrders();

    Mono<OrderResponse> getOrderById(Long id);

    Mono<OrderResponse> createOrder(OrderRequest request);

    Mono<OrderResponse> updateOrderStatus(Long id, String status);

    Mono<Void> deleteOrder(Long id);

    Flux<OrderResponse> getOrdersByRestaurantId(Long restaurantId);

    Flux<OrderResponse> getOrdersByCustomerPhone(String customerPhone);

    Flux<OrderResponse> getOrdersByStatus(String status);
}