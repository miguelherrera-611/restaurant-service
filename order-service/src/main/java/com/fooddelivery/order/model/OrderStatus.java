package com.fooddelivery.order.model;

public enum OrderStatus {
    PENDING,           // Pedido pendiente
    CONFIRMED,         // Confirmado por el restaurante
    PREPARING,         // En preparación
    READY_FOR_PICKUP,  // Listo para recoger
    IN_DELIVERY,       // En camino
    DELIVERED,         // Entregado
    CANCELLED          // Cancelado
}