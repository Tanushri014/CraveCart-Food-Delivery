package com.foodapp.restaurantservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.foodapp.restaurantservice.dto.RestaurantRequest;
import com.foodapp.restaurantservice.dto.RestaurantResponse;
import com.foodapp.restaurantservice.service.RestaurantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping
    public List<RestaurantResponse> findByCity(@RequestParam String city) {
        return restaurantService.findByCity(city);
    }

    @GetMapping("/{id}")
    public RestaurantResponse findById(@PathVariable Long id) {
        return restaurantService.findById(id);
    }
    
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantResponse register(Authentication auth,
            @Valid @RequestBody RestaurantRequest request) {
        return restaurantService.register(Long.valueOf(auth.getName()), request);
    }

    @GetMapping("/mine")
    public RestaurantResponse mine(Authentication auth) {
        return restaurantService.findMine(Long.valueOf(auth.getName()));
    }

    @PutMapping("/{id}")
    public RestaurantResponse update(Authentication auth, @PathVariable Long id,
            @Valid @RequestBody RestaurantRequest request) {
        return restaurantService.update(Long.valueOf(auth.getName()), id, request);
    }
}