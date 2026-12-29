package com.foodapp.orderservice.client;

import java.math.BigDecimal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "delivery-service")
public interface DeliveryClient {
    @GetMapping("/delivery/charge")
    Charge charge(@RequestHeader("Authorization") String token,
            @RequestParam("fromLat") Double fromLat, @RequestParam("fromLon") Double fromLon,
            @RequestParam("toLat") Double toLat, @RequestParam("toLon") Double toLon);

    record Charge(BigDecimal charge) {
    }
}