package com.foodapp.menuservice.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.foodapp.menuservice.dto.MenuItemRequest;
import com.foodapp.menuservice.entity.MenuItem;
import com.foodapp.menuservice.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class MenuController {
    private final MenuService service;

    @PostMapping("/menu-items")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem add(@RequestHeader("Authorization") String token,
            @Valid @RequestBody MenuItemRequest request) {
        return service.add(token, request);
    }

    @PutMapping("/menu-items/{id}")
    public MenuItem update(@RequestHeader("Authorization") String token,
            @PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
        return service.update(token, id, request);
    }

    @PatchMapping("/menu-items/{id}/availability")
    public MenuItem availability(@RequestHeader("Authorization") String token,
            @PathVariable Long id, @RequestParam boolean available) {
        return service.setAvailability(token, id, available);
    }
@DeleteMapping("/menu-items/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void delete(@RequestHeader("Authorization") String token, @PathVariable Long id) {
    service.delete(token, id);
}
    @GetMapping("/restaurants/{restaurantId}/menu")
    public List<MenuItem> menu(@PathVariable Long restaurantId) {
        return service.menu(restaurantId);
    }

    @GetMapping("/menu-items")
    public List<MenuItem> byIds(@RequestParam List<Long> ids) {
        return service.byIds(ids);
    }
}