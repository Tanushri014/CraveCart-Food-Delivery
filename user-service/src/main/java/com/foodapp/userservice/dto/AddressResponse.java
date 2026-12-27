package com.foodapp.userservice.dto;

import com.foodapp.userservice.entity.Address;

public record AddressResponse(
        Long id,
        String label,
        String addressLine,
        String city,
        double latitude,
        double longitude,
        String receiverName,
        String receiverPhone,
        boolean isDefault) {

    public static AddressResponse from(Address a) {
        return new AddressResponse(
                a.getId(),
                a.getLabel(),
                a.getAddressLine(),
                a.getCity(),
                a.getLatitude(),
                a.getLongitude(),
                a.getReceiverName(),
                a.getReceiverPhone(),
                a.isDefault());
    }
}