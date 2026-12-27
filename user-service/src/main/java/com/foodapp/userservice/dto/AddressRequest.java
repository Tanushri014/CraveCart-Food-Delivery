package com.foodapp.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddressRequest(
        @NotBlank String label,
        @NotBlank String addressLine,
        @NotBlank String city,
        @NotNull Double latitude,
        @NotNull Double longitude,
        String receiverName,
        String receiverPhone,
        boolean isDefault) {
}