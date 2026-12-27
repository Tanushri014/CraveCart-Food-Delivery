package com.foodapp.menuservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "restaurant-service")
public interface RestaurantClient {

    @GetMapping("/restaurants/mine")
    RestaurantInfo mine(@RequestHeader("Authorization") String token);

    record RestaurantInfo(Long id) {
    }
}