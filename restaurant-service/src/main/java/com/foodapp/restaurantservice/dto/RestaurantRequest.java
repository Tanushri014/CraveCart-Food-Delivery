package com.foodapp.restaurantservice.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RestaurantRequest(
        @NotBlank String name,
        String description,
        String imageUrl,
        @NotBlank String phone,
        @NotBlank String address,
        @NotBlank String city,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @NotNull LocalTime openingTime,
        @NotNull LocalTime closingTime) {
}