package com.foodapp.deliveryservice.client;

import java.util.List;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "order-service")
public interface OrderClient {
    @GetMapping("/orders/available")
    List<Map<String, Object>> available(@RequestHeader("Authorization") String token,
            @RequestParam("city") String city);

    @PostMapping("/orders/{id}/assign")
    Map<String, Object> assign(@RequestHeader("Authorization") String token,
            @PathVariable("id") Long id);
}