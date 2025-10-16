package com.fooddelivery.order.controller;

import com.fooddelivery.order.dto.OrderRequest;
import com.fooddelivery.order.dto.OrderResponse;
import com.fooddelivery.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public Flux<OrderResponse> getAllOrders() {
        log.info("GET /api/orders - Listar todos los pedidos");
        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<OrderResponse>> getOrderById(@PathVariable Long id) {
        log.info("GET /api/orders/{} - Obtener pedido por ID", id);
        return orderService.getOrderById(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping
    public Mono<ResponseEntity<OrderResponse>> createOrder(
            @Valid @RequestBody OrderRequest request) {
        log.info("POST /api/orders - Crear nuevo pedido");
        return orderService.createOrder(request)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created));
    }

    @PutMapping("/{id}/status")
    public Mono<ResponseEntity<OrderResponse>> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        log.info("PUT /api/orders/{}/status - Actualizar estado del pedido", id);
        String status = statusUpdate.get("status");

        if (status == null || status.isBlank()) {
            return Mono.just(ResponseEntity.badRequest().build());
        }

        return orderService.updateOrderStatus(id, status)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteOrder(@PathVariable Long id) {
        log.info("DELETE /api/orders/{} - Eliminar pedido", id);
        return orderService.deleteOrder(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public Flux<OrderResponse> getOrdersByRestaurantId(@PathVariable Long restaurantId) {
        log.info("GET /api/orders/restaurant/{} - Obtener pedidos por restaurante", restaurantId);
        return orderService.getOrdersByRestaurantId(restaurantId);
    }

    @GetMapping("/customer/{phone}")
    public Flux<OrderResponse> getOrdersByCustomerPhone(@PathVariable String phone) {
        log.info("GET /api/orders/customer/{} - Obtener pedidos por teléfono", phone);
        return orderService.getOrdersByCustomerPhone(phone);
    }

    @GetMapping("/status/{status}")
    public Flux<OrderResponse> getOrdersByStatus(@PathVariable String status) {
        log.info("GET /api/orders/status/{} - Obtener pedidos por estado", status);
        return orderService.getOrdersByStatus(status);
    }
}