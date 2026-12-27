package com.foodapp.restaurantservice.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.foodapp.restaurantservice.dto.RestaurantRequest;
import com.foodapp.restaurantservice.dto.RestaurantResponse;
import com.foodapp.restaurantservice.entity.Restaurant;
import com.foodapp.restaurantservice.repository.RestaurantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantResponse register(Long ownerId, RestaurantRequest dto) {
        if (restaurantRepository.findByOwnerId(ownerId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You already have a restaurant");
        }

        Restaurant r = new Restaurant();
        r.setOwnerId(ownerId);
        r.setName(dto.name());
        r.setDescription(dto.description());
        r.setImageUrl(dto.imageUrl());
        r.setPhone(dto.phone());
        r.setAddress(dto.address());
        r.setCity(dto.city());
        r.setLatitude(dto.latitude());
        r.setLongitude(dto.longitude());
        r.setOpeningTime(dto.openingTime());
        r.setClosingTime(dto.closingTime());

        return RestaurantResponse.from(restaurantRepository.save(r));
    }
    
    public List<RestaurantResponse> findByCity(String city){
    	 List <Restaurant> allRestaurants=restaurantRepository.findByCityIgnoreCase(city);
    	return allRestaurants.stream().map(RestaurantResponse::from).toList();
    	
    }
    public RestaurantResponse findMine(Long ownerId) {
        return restaurantRepository.findByOwnerId(ownerId)
                .map(RestaurantResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public RestaurantResponse update(Long ownerId, Long id, RestaurantRequest dto) {
        Restaurant r = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!r.getOwnerId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        r.setName(dto.name());
        r.setDescription(dto.description());
        r.setImageUrl(dto.imageUrl());
        r.setPhone(dto.phone());
        r.setAddress(dto.address());
        r.setCity(dto.city());
        r.setLatitude(dto.latitude());
        r.setLongitude(dto.longitude());
        r.setOpeningTime(dto.openingTime());
        r.setClosingTime(dto.closingTime());
        return RestaurantResponse.from(restaurantRepository.save(r));
    }
    
    public RestaurantResponse findById(Long id) {
    	Restaurant r=restaurantRepository.findById(id).orElseThrow(()->new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Restaurant not found"));
    	
    	return RestaurantResponse.from(r);
    }
    
    
    
    
}