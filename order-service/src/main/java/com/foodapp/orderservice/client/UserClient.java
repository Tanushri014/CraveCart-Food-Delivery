package com.foodapp.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/users/me/addresses/{id}")
    Address address(@RequestHeader("Authorization") String token, @PathVariable("id") Long id);

    record Address(String addressLine, String city, Double latitude,
                   Double longitude, String receiverName, String receiverPhone) {
    }
}