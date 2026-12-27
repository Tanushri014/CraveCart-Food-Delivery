package com.foodapp.userservice.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.foodapp.userservice.dto.AddressRequest;
import com.foodapp.userservice.dto.AddressResponse;
import com.foodapp.userservice.service.AddressService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
	@RequestMapping("/users/me")
	@RequiredArgsConstructor
	public class UserController {
	    private final AddressService addressService;

	    @GetMapping
	    public Map<String, String> me(Authentication auth) {
	        return Map.of("userId", auth.getName());
	    }

	    @PostMapping("/addresses")
	    @ResponseStatus(HttpStatus.CREATED)
	    public AddressResponse add(Authentication auth,
	            @Valid @RequestBody AddressRequest request) {
	        return addressService.add(Long.valueOf(auth.getName()), request);
	    }

	    @GetMapping("/addresses")
	    public List<AddressResponse> list(Authentication auth) {
	        return addressService.list(Long.valueOf(auth.getName()));
	    }

	    @GetMapping("/addresses/{id}")
	    public AddressResponse get(Authentication auth, @PathVariable Long id) {
	        return addressService.get(Long.valueOf(auth.getName()), id);
	    }
	}