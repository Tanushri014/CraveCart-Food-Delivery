package com.foodapp.orderservice.controller;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.foodapp.orderservice.entity.FoodOrder;
import com.foodapp.orderservice.service.OrderStatusService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderStatusController {
    private final OrderStatusService service;

    @GetMapping("/restaurant/{restaurantId}")
    public List<FoodOrder> forRestaurant(Authentication auth, @PathVariable Long restaurantId) {
        return service.forRestaurant(id(auth), restaurantId);
    }
    @GetMapping("/assigned")
public List<FoodOrder> assigned(Authentication auth) {
    return service.assigned(id(auth));
}
@PatchMapping("/{orderId}/cancel")
public FoodOrder cancel(Authentication auth, @PathVariable Long orderId) {
    return service.cancel(id(auth), orderId);
}
    @PatchMapping("/{orderId}/restaurant-status")
    public FoodOrder restaurantStatus(Authentication auth, @PathVariable Long orderId,
            @RequestParam String status, @RequestParam(required = false) String reason) {
        return service.restaurantUpdate(id(auth), orderId, status, reason);
    }

    @GetMapping("/available")
    public List<FoodOrder> available(@RequestParam String city) {
        return service.available(city);
    }

    @PostMapping("/{orderId}/assign")
    public FoodOrder assign(Authentication auth, @PathVariable Long orderId) {
        return service.assign(id(auth), orderId);
    }

    @PatchMapping("/{orderId}/delivery-status")
    public FoodOrder deliveryStatus(Authentication auth, @PathVariable Long orderId,
            @RequestParam String status) {
        return service.deliveryUpdate(id(auth), orderId, status);
    }

    @PatchMapping("/{orderId}/payment")
    public FoodOrder payment(Authentication auth, @PathVariable Long orderId) {
        return service.paid(id(auth), orderId);
    }

    private Long id(Authentication auth) {
        return Long.valueOf(auth.getName());
    }
}