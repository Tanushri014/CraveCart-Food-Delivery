package com.foodapp.orderservice.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.foodapp.orderservice.entity.FoodOrder;

public interface OrderRepository extends JpaRepository<FoodOrder, Long> {
    List<FoodOrder> findByUserId(Long userId);
}