package com.foodapp.restaurantservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodapp.restaurantservice.entity.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant,Long> {
	
	
	List<Restaurant> findByCityIgnoreCase(String city);
	
	Optional<Restaurant> findByOwnerId(Long ownerId);
	
	
	


}
