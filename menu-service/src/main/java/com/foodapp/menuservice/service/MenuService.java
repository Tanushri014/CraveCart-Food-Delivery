package com.foodapp.menuservice.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.foodapp.menuservice.client.RestaurantClient;
import com.foodapp.menuservice.dto.MenuItemRequest;
import com.foodapp.menuservice.entity.MenuItem;
import com.foodapp.menuservice.repository.MenuItemRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuItemRepository repository;
    private final RestaurantClient restaurantClient;

    public MenuItem add(String token, MenuItemRequest request) {
        MenuItem item = new MenuItem();
        item.setRestaurantId(myRestaurantId(token));
        copy(request, item);
        return repository.save(item);
    }
public void delete(String token, Long id) {
    repository.delete(ownedItem(token, id));
}
    public MenuItem update(String token, Long id, MenuItemRequest request) {
        MenuItem item = ownedItem(token, id);
        copy(request, item);
        return repository.save(item);
    }

    public MenuItem setAvailability(String token, Long id, boolean available) {
        MenuItem item = ownedItem(token, id);
        item.setAvailable(available);
        return repository.save(item);
    }

    public List<MenuItem> menu(Long restaurantId) {
        return repository.findByRestaurantId(restaurantId);
    }

    public List<MenuItem> byIds(List<Long> ids) {
        return repository.findAllById(ids);
    }

    private MenuItem ownedItem(String token, Long id) {
        MenuItem item = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!item.getRestaurantId().equals(myRestaurantId(token))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return item;
    }

    private Long myRestaurantId(String token) {
        try {
            return restaurantClient.mine(token).id();
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Register a restaurant first");
        } catch (FeignException e) {
            System.out.println("Restaurant call failed: " + e.status() + " - " + e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Please try again later");
        }
    }

    private void copy(MenuItemRequest r, MenuItem item) {
        item.setName(r.name());
        item.setDescription(r.description());
        item.setCategory(r.category());
        item.setPrice(r.price());
        item.setQuantityGrams(r.quantityGrams());
        item.setImageUrl(r.imageUrl());
    }
}