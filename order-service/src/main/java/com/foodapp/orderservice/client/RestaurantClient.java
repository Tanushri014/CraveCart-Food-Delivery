package com.foodapp.orderservice.client;

import java.time.LocalTime;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "restaurant-service")
public interface RestaurantClient {
    @GetMapping("/restaurants/{id}")
    Restaurant get(@PathVariable("id") Long id);

    record Restaurant(Long ownerId, String name, String address, Double latitude,
            Double longitude, LocalTime openingTime, LocalTime closingTime) {
}
    
    
    
}