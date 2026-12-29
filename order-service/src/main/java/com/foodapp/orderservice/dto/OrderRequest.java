package com.foodapp.orderservice.dto;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record OrderRequest(
        @NotNull Long restaurantId,
        @NotNull Long addressId,
        @NotEmpty List<@Valid Item> items) {

    public record Item(@NotNull Long menuItemId,
                       @NotNull @Min(1) @Max(20) Integer quantity) {
    }
}