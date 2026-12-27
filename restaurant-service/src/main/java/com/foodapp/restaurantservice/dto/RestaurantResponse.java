package com.foodapp.restaurantservice.dto;

import java.time.LocalTime;

import com.foodapp.restaurantservice.entity.Restaurant;

public record RestaurantResponse(
        Long id,
        Long ownerId,
        String name,
        String description,
        String imageUrl,
        String phone,
        String address,
        String city,
        Double latitude,
        Double longitude,
        LocalTime openingTime,
        LocalTime closingTime,
        Double rating) {

    public static RestaurantResponse from(Restaurant r) {
        return new RestaurantResponse(
                r.getId(), r.getOwnerId(), r.getName(), r.getDescription(),
                r.getImageUrl(), r.getPhone(), r.getAddress(), r.getCity(),
                r.getLatitude(), r.getLongitude(), r.getOpeningTime(),
                r.getClosingTime(), r.getRating());
    }
}