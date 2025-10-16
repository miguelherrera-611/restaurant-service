package com.fooddelivery.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @NotBlank(message = "La dirección es obligatoria")
    private String address;

    private String phone;

    @NotBlank(message = "El tipo de cocina es obligatorio")
    private String cuisineType;

    private Double rating;

    @NotNull(message = "El tiempo de entrega es obligatorio")
    @Positive(message = "El tiempo de entrega debe ser positivo")
    private Integer deliveryTimeMinutes;

    private Boolean isOpen;
}