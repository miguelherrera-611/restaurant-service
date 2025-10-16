package com.fooddelivery.order.service.impl;

import com.fooddelivery.order.dto.*;
import com.fooddelivery.order.exception.OrderNotFoundException;
import com.fooddelivery.order.exception.RestaurantNotAvailableException;
import com.fooddelivery.order.model.Order;
import com.fooddelivery.order.model.OrderItem;
import com.fooddelivery.order.model.OrderStatus;
import com.fooddelivery.order.repository.OrderItemRepository;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.order.service.OrderService;
import com.fooddelivery.order.service.RestaurantClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final RestaurantClientService restaurantClientService;

    @Override
    public Flux<OrderResponse> getAllOrders() {
        log.info("Obteniendo todos los pedidos");
        return orderRepository.findAll()
                .flatMap(this::buildOrderResponse)
                .doOnComplete(() -> log.info("Pedidos obtenidos exitosamente"));
    }

    @Override
    public Mono<OrderResponse> getOrderById(Long id) {
        log.info("Obteniendo pedido con ID: {}", id);
        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new OrderNotFoundException("Pedido no encontrado con ID: " + id)))
                .flatMap(this::buildOrderResponse)
                .doOnSuccess(order -> log.info("Pedido encontrado: ID {}", order.getId()));
    }

    @Override
    @Transactional
    public Mono<OrderResponse> createOrder(OrderRequest request) {
        log.info("Creando nuevo pedido para restaurante ID: {}", request.getRestaurantId());

        // Verificar que el restaurante existe y está disponible
        return restaurantClientService.isRestaurantAvailable(request.getRestaurantId())
                .flatMap(isAvailable -> {
                    if (!isAvailable) {
                        return Mono.error(new RestaurantNotAvailableException(
                                "El restaurante no está disponible o está cerrado"
                        ));
                    }

                    // Calcular total del pedido
                    BigDecimal totalAmount = request.getItems().stream()
                            .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    // Crear el pedido
                    Order order = Order.builder()
                            .restaurantId(request.getRestaurantId())
                            .customerName(request.getCustomerName())
                            .customerAddress(request.getCustomerAddress())
                            .customerPhone(request.getCustomerPhone())
                            .status(OrderStatus.PENDING.name())
                            .totalAmount(totalAmount)
                            .deliveryNotes(request.getDeliveryNotes())
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return orderRepository.save(order)
                            .flatMap(savedOrder -> {
                                // Crear los items del pedido
                                Flux<OrderItem> itemsFlux = Flux.fromIterable(request.getItems())
                                        .map(itemRequest -> {
                                            BigDecimal subtotal = itemRequest.getUnitPrice()
                                                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

                                            return OrderItem.builder()
                                                    .orderId(savedOrder.getId())
                                                    .productName(itemRequest.getProductName())
                                                    .quantity(itemRequest.getQuantity())
                                                    .unitPrice(itemRequest.getUnitPrice())
                                                    .subtotal(subtotal)
                                                    .specialInstructions(itemRequest.getSpecialInstructions())
                                                    .createdAt(LocalDateTime.now())
                                                    .build();
                                        })
                                        .flatMap(orderItemRepository::save);

                                return itemsFlux.collectList()
                                        .flatMap(items -> buildOrderResponse(savedOrder));
                            });
                })
                .doOnSuccess(created -> log.info("Pedido creado con ID: {}", created.getId()));
    }

    @Override
    public Mono<OrderResponse> updateOrderStatus(Long id, String status) {
        log.info("Actualizando estado del pedido ID: {} a {}", id, status);

        // Validar que el estado es válido
        try {
            OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Mono.error(new IllegalArgumentException("Estado de pedido inválido: " + status));
        }

        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new OrderNotFoundException("Pedido no encontrado con ID: " + id)))
                .flatMap(existingOrder -> {
                    existingOrder.setStatus(status.toUpperCase());
                    existingOrder.setUpdatedAt(LocalDateTime.now());
                    return orderRepository.save(existingOrder);
                })
                .flatMap(this::buildOrderResponse)
                .doOnSuccess(updated -> log.info("Estado del pedido actualizado: {}", updated.getStatus()));
    }

    @Override
    @Transactional
    public Mono<Void> deleteOrder(Long id) {
        log.info("Eliminando pedido con ID: {}", id);

        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(new OrderNotFoundException("Pedido no encontrado con ID: " + id)))
                .flatMap(order -> orderItemRepository.deleteByOrderId(order.getId())
                        .then(orderRepository.delete(order)))
                .doOnSuccess(unused -> log.info("Pedido eliminado con ID: {}", id));
    }

    @Override
    public Flux<OrderResponse> getOrdersByRestaurantId(Long restaurantId) {
        log.info("Obteniendo pedidos del restaurante ID: {}", restaurantId);
        return orderRepository.findByRestaurantId(restaurantId)
                .flatMap(this::buildOrderResponse);
    }

    @Override
    public Flux<OrderResponse> getOrdersByCustomerPhone(String customerPhone) {
        log.info("Obteniendo pedidos del cliente con teléfono: {}", customerPhone);
        return orderRepository.findByCustomerPhone(customerPhone)
                .flatMap(this::buildOrderResponse);
    }

    @Override
    public Flux<OrderResponse> getOrdersByStatus(String status) {
        log.info("Obteniendo pedidos con estado: {}", status);
        return orderRepository.findByStatus(status.toUpperCase())
                .flatMap(this::buildOrderResponse);
    }

    // Método auxiliar para construir la respuesta con los items
    private Mono<OrderResponse> buildOrderResponse(Order order) {
        return orderItemRepository.findByOrderId(order.getId())
                .map(this::mapToItemResponse)
                .collectList()
                .flatMap(items ->
                        restaurantClientService.getRestaurantById(order.getRestaurantId())
                                .map(restaurant -> OrderResponse.builder()
                                        .id(order.getId())
                                        .restaurantId(order.getRestaurantId())
                                        .restaurantName(restaurant.getName())
                                        .customerName(order.getCustomerName())
                                        .customerAddress(order.getCustomerAddress())
                                        .customerPhone(order.getCustomerPhone())
                                        .status(order.getStatus())
                                        .totalAmount(order.getTotalAmount())
                                        .deliveryNotes(order.getDeliveryNotes())
                                        .items(items)
                                        .createdAt(order.getCreatedAt())
                                        .updatedAt(order.getUpdatedAt())
                                        .build())
                                .onErrorReturn(OrderResponse.builder()
                                        .id(order.getId())
                                        .restaurantId(order.getRestaurantId())
                                        .restaurantName("Restaurante no disponible")
                                        .customerName(order.getCustomerName())
                                        .customerAddress(order.getCustomerAddress())
                                        .customerPhone(order.getCustomerPhone())
                                        .status(order.getStatus())
                                        .totalAmount(order.getTotalAmount())
                                        .deliveryNotes(order.getDeliveryNotes())
                                        .items(items)
                                        .createdAt(order.getCreatedAt())
                                        .updatedAt(order.getUpdatedAt())
                                        .build())
                );
    }

    private OrderItemResponse mapToItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .orderId(item.getOrderId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .subtotal(item.getSubtotal())
                .specialInstructions(item.getSpecialInstructions())
                .createdAt(item.getCreatedAt())
                .build();
    }
}