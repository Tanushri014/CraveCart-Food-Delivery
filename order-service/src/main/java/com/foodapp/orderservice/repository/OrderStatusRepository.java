package com.foodapp.orderservice.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.foodapp.orderservice.entity.FoodOrder;

public interface OrderStatusRepository extends JpaRepository<FoodOrder, Long> {
    List<FoodOrder> findByRestaurantId(Long restaurantId);
    List<FoodOrder> findByStatusAndCityIgnoreCase(String status, String city);

    // only one partner can succeed
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update FoodOrder o set o.status = 'PARTNER_ASSIGNED', o.deliveryPartnerId = :partnerId "
            + "where o.id = :id and o.status = 'ACCEPTED'")
    int assign(@Param("id") Long id, @Param("partnerId") Long partnerId);
@Modifying
@Transactional
@Query("update FoodOrder o set o.status = 'CANCELLED' where o.id = :id and o.userId = :userId "
        + "and o.status in ('PLACED', 'ACCEPTED', 'PARTNER_ASSIGNED')")
int cancelByCustomer(@Param("id") Long id, @Param("userId") Long userId);
    @Transactional
    @Modifying
    @Query("update FoodOrder o set o.status = 'CANCELLED', "
            + "o.rejectionReason = 'No delivery partner available' "
            + "where o.status = 'ACCEPTED' and o.acceptedAt < :limit")
    int cancelUnassigned(@Param("limit") LocalDateTime limit);



    List<FoodOrder> findByDeliveryPartnerId(Long deliveryPartnerId);
}