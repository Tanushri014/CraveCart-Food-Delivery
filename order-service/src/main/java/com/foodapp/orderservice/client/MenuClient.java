package com.foodapp.orderservice.client;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "menu-service")
public interface MenuClient {
    @GetMapping("/menu-items")
    List<Dish> byIds(@RequestParam("ids") List<Long> ids);

    record Dish(Long id, Long restaurantId, String name, BigDecimal price, boolean available) {
    }
}