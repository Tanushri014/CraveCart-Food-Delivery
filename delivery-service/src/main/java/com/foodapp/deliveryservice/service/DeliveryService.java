package com.foodapp.deliveryservice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.foodapp.deliveryservice.client.OrderClient;
import com.foodapp.deliveryservice.entity.DeliveryPartner;
import com.foodapp.deliveryservice.repository.DeliveryPartnerRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeliveryService {
    private final DeliveryPartnerRepository repository;
    private final OrderClient orderClient;

    public DeliveryPartner create(Long userId, String city, String vehicleType) {
        if (repository.findByUserId(userId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Profile already exists");
        }
        DeliveryPartner p = new DeliveryPartner();
        p.setUserId(userId);
        p.setCity(city);
        p.setVehicleType(vehicleType);
        return repository.save(p);
    }

    public DeliveryPartner setAvailable(Long userId, boolean available) {
        DeliveryPartner p = find(userId);
        p.setAvailable(available);
        return repository.save(p);
    }

    public List<Map<String, Object>> orders(Long userId, String token) {
        DeliveryPartner p = online(userId);
        try {
            return orderClient.available(token, p.getCity());
        } catch (FeignException e) {
            throw unavailable();
        }
    }

    public Map<String, Object> accept(Long userId, String token, Long orderId) {
        online(userId);
        try {
            return orderClient.assign(token, orderId);
        } catch (FeignException.Conflict e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is not available");
        } catch (FeignException e) {
            throw unavailable();
        }
    }

    // ₹20 + ₹8 per km, straight-line distance
    public BigDecimal charge(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.pow(Math.sin(dLon / 2), 2);
        double km = 2 * 6371 * Math.asin(Math.sqrt(a));
        return BigDecimal.valueOf(20 + 8 * km).setScale(0, RoundingMode.HALF_UP);
    }

    private DeliveryPartner find(Long userId) {
        return repository.findByUserId(userId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Create your profile first"));
    }

    private DeliveryPartner online(Long userId) {
        DeliveryPartner p = find(userId);
        if (!p.isAvailable()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are offline");
        }
        return p;
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Please try again later");
    }
}