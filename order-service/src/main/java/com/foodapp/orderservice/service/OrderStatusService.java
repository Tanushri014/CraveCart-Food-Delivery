package com.foodapp.orderservice.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.foodapp.orderservice.client.RestaurantClient;
import com.foodapp.orderservice.entity.FoodOrder;
import com.foodapp.orderservice.repository.OrderStatusRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderStatusService {
    private final OrderStatusRepository repository;
    private final RestaurantClient restaurantClient;

    public List<FoodOrder> forRestaurant(Long ownerId, Long restaurantId) {
        checkOwner(ownerId, restaurantId);
        return repository.findByRestaurantId(restaurantId);
    }

    public FoodOrder restaurantUpdate(Long ownerId, Long id, String status, String reason) {
        FoodOrder order = find(id);
        checkOwner(ownerId, order.getRestaurantId());
        switch (status) {
            case "ACCEPTED" -> {
                require(order, "PLACED");
                order.setAcceptedAt(LocalDateTime.now());
            }
            case "REJECTED" -> {
                require(order, "PLACED");
                order.setRejectionReason(reason);
            }
            case "PREPARING" -> require(order, "PARTNER_ASSIGNED");
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
        order.setStatus(status);
        return repository.save(order);
    }
public List<FoodOrder> assigned(Long partnerId) {
    return repository.findByDeliveryPartnerId(partnerId);
}
    public List<FoodOrder> available(String city) {
        return repository.findByStatusAndCityIgnoreCase("ACCEPTED", city);
    }

    public FoodOrder assign(Long partnerId, Long id) {
        if (repository.assign(id, partnerId) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is not available");
        }
        return find(id);
    }
public FoodOrder cancel(Long userId, Long id) {
    if (repository.cancelByCustomer(id, userId) == 0) {
        if (!find(id).getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT, "This order can't be cancelled now");
    }
    return find(id);
}
    public FoodOrder deliveryUpdate(Long partnerId, Long id, String status) {
        FoodOrder order = ofPartner(partnerId, id);
        switch (status) {
            case "PICKED_UP" -> require(order, "PREPARING");
            case "DELIVERED" -> {
                require(order, "PICKED_UP");
                if (!"PAID".equals(order.getPaymentStatus())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment is pending");
                }
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
        order.setStatus(status);
        return repository.save(order);
    }

    public FoodOrder paid(Long partnerId, Long id) {
        FoodOrder order = ofPartner(partnerId, id);
        require(order, "PICKED_UP");
        order.setPaymentStatus("PAID");
        return repository.save(order);
    }

    @Scheduled(fixedDelay = 60000)
    public void cancelUnassigned() {
        repository.cancelUnassigned(LocalDateTime.now().minusMinutes(10));
    }

    private FoodOrder find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private FoodOrder ofPartner(Long partnerId, Long id) {
        FoodOrder order = find(id);
        if (!partnerId.equals(order.getDeliveryPartnerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return order;
    }

    private void checkOwner(Long ownerId, Long restaurantId) {
        if (!ownerId.equals(restaurantClient.get(restaurantId).ownerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private void require(FoodOrder order, String expected) {
        if (!expected.equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order is " + order.getStatus());
        }
    }
}