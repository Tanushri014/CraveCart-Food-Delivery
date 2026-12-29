package com.foodapp.orderservice.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.foodapp.orderservice.dto.OrderRequest;
import com.foodapp.orderservice.entity.FoodOrder;
import com.foodapp.orderservice.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService service;

    @PostMapping("/quote")
    public FoodOrder quote(Authentication auth, @RequestHeader("Authorization") String token,
            @Valid @RequestBody OrderRequest request) {
        return service.quote(Long.valueOf(auth.getName()), token, request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoodOrder place(Authentication auth, @RequestHeader("Authorization") String token,
            @Valid @RequestBody OrderRequest request) {
        return service.place(Long.valueOf(auth.getName()), token, request);
    }

    @GetMapping("/my")
    public List<FoodOrder> mine(Authentication auth) {
        return service.mine(Long.valueOf(auth.getName()));
    }

    @GetMapping("/{id}")
    public FoodOrder get(Authentication auth, @PathVariable Long id) {
        return service.get(Long.valueOf(auth.getName()), id);
    }
}