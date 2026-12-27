package com.foodapp.menuservice.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.foodapp.menuservice.entity.MenuItem;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurantId(Long restaurantId);
}