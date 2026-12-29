package com.foodapp.deliveryservice.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.foodapp.deliveryservice.entity.DeliveryPartner;
import com.foodapp.deliveryservice.service.DeliveryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/delivery")
@RequiredArgsConstructor
public class DeliveryController {
    private final DeliveryService service;

    public record PartnerRequest(@NotBlank String city, String vehicleType) {
    }

    @PostMapping("/partners")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryPartner create(Authentication auth, @Valid @RequestBody PartnerRequest r) {
        return service.create(id(auth), r.city(), r.vehicleType());
    }

    @PatchMapping("/partners/me/availability")
    public DeliveryPartner availability(Authentication auth,
            @RequestParam("available") boolean available) {
        return service.setAvailable(id(auth), available);
    }

    @GetMapping("/orders/available")
    public List<Map<String, Object>> orders(Authentication auth,
            @RequestHeader("Authorization") String token) {
        return service.orders(id(auth), token);
    }

    @PostMapping("/orders/{orderId}/accept")
    public Map<String, Object> accept(Authentication auth,
            @RequestHeader("Authorization") String token,
            @PathVariable("orderId") Long orderId) {
        return service.accept(id(auth), token, orderId);
    }

    @GetMapping("/charge")
    public Map<String, BigDecimal> charge(
            @RequestParam("fromLat") double fromLat, @RequestParam("fromLon") double fromLon,
            @RequestParam("toLat") double toLat, @RequestParam("toLon") double toLon) {
        return Map.of("charge", service.charge(fromLat, fromLon, toLat, toLon));
    }

    private Long id(Authentication auth) {
        return Long.valueOf(auth.getName());
    }
}