package com.foodapp.menuservice.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record MenuItemRequest(
        @NotBlank String name,
        String description,
        @NotBlank String category,
        @NotNull @Positive BigDecimal price,
        @Positive Integer quantityGrams,
        String imageUrl) {
}