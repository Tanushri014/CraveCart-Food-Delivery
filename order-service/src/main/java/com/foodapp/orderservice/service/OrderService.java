package com.foodapp.orderservice.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.foodapp.orderservice.client.DeliveryClient;
import com.foodapp.orderservice.client.MenuClient;
import com.foodapp.orderservice.client.RestaurantClient;
import com.foodapp.orderservice.client.UserClient;
import com.foodapp.orderservice.dto.OrderRequest;
import com.foodapp.orderservice.entity.FoodOrder;
import com.foodapp.orderservice.entity.OrderItem;
import com.foodapp.orderservice.repository.OrderRepository;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository repository;
    private final UserClient userClient;
    private final RestaurantClient restaurantClient;
    private final MenuClient menuClient;
    private final DeliveryClient deliveryClient;
    private final CircuitBreakerFactory<?, ?> breakers;

    public FoodOrder quote(Long userId, String token, OrderRequest request) {
        var address = call("user", () -> userClient.address(token, request.addressId()));
        var restaurant = call("restaurant", () -> restaurantClient.get(request.restaurantId()));
        if (!isOpen(restaurant.openingTime(), restaurant.closingTime())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Restaurant is closed");
        }
        
        var ids = request.items().stream().map(OrderRequest.Item::menuItemId).toList();
        var dishes = call("menu", () -> menuClient.byIds(ids)).stream()
                .collect(Collectors.toMap(MenuClient.Dish::id, Function.identity()));

        FoodOrder order = new FoodOrder();
        BigDecimal total = BigDecimal.ZERO;
        for (var line : request.items()) {
            var dish = dishes.get(line.menuItemId());
            if (dish == null || !dish.restaurantId().equals(request.restaurantId())
                    || !dish.available()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Item " + line.menuItemId() + " is not available");
            }
            OrderItem item = new OrderItem();
            item.setMenuItemId(dish.id());
            item.setItemName(dish.name());
            item.setPrice(dish.price());
            item.setQuantity(line.quantity());
            item.setItemTotal(dish.price().multiply(BigDecimal.valueOf(line.quantity())));
            total = total.add(item.getItemTotal());
            order.getItems().add(item);
        }

        BigDecimal charge = breakers.create("delivery").run(
                () -> deliveryClient.charge(token, restaurant.latitude(), restaurant.longitude(),
                        address.latitude(), address.longitude()).charge(),
                error -> {
    System.out.println("Delivery charge failed: " + error);
    return BigDecimal.valueOf(50);
});
        order.setUserId(userId);
        order.setRestaurantId(request.restaurantId());
        order.setRestaurantName(restaurant.name());
        order.setRestaurantAddress(restaurant.address());
        order.setDeliveryAddress(address.addressLine());
        order.setCity(address.city());
        order.setLatitude(address.latitude());
        order.setLongitude(address.longitude());
        order.setReceiverName(address.receiverName());
        order.setReceiverPhone(address.receiverPhone());
        order.setDeliveryCharge(charge);
        order.setTotalAmount(total.add(charge));
        return order;
    }

    public FoodOrder place(Long userId, String token, OrderRequest request) {
        FoodOrder order = quote(userId, token, request);
        order.setStatus("PLACED");
        order.setPaymentStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        return repository.save(order);
    }

    public List<FoodOrder> mine(Long userId) {
        return repository.findByUserId(userId);
    }

    public FoodOrder get(Long userId, Long id) {
        return repository.findById(id)
                .filter(o -> o.getUserId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private boolean isOpen(LocalTime open, LocalTime close) {
        LocalTime now = LocalTime.now(ZoneId.of("Asia/Kolkata"));
        boolean sameDay = open.isBefore(close);
        return sameDay ? !now.isBefore(open) && now.isBefore(close)
                       : !now.isBefore(open) || now.isBefore(close);
    }

    private <T> T call(String name, Supplier<T> remote) {
        return breakers.create(name).run(remote, error -> {
            if (error instanceof FeignException.NotFound) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Address or restaurant not found");
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Please try again later");
        });
    }
}