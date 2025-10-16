package com.fooddelivery.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantDTO {

    private Long id;
    private String name;
    private String address;
    private String phone;
    private String cuisineType;
    private Double rating;
    private Integer deliveryTimeMinutes;
    private Boolean isOpen;
}