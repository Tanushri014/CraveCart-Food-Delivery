package com.foodapp.deliveryservice.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.foodapp.deliveryservice.entity.DeliveryPartner;

public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    Optional<DeliveryPartner> findByUserId(Long userId);
}