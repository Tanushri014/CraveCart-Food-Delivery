package com.foodapp.userservice.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.foodapp.userservice.dto.AddressRequest;
import com.foodapp.userservice.dto.AddressResponse;
import com.foodapp.userservice.entity.Address;
import com.foodapp.userservice.repository.AddressRepository;
import com.foodapp.userservice.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

//service
@Service
@RequiredArgsConstructor
public class AddressService {
 private final AddressRepository addressRepository;
 private final UserRepository userRepository;

 @Transactional
 public AddressResponse add(Long userId, AddressRequest r) {
     List<Address> existing = addressRepository.findByUserId(userId);
     boolean makeDefault = existing.isEmpty() || r.isDefault();
     if (makeDefault) {
         existing.forEach(a -> a.setDefault(false));
     }

     Address a = new Address();
     a.setUser(userRepository.getReferenceById(userId));
     a.setLabel(r.label());
     a.setAddressLine(r.addressLine());
     a.setCity(r.city());
     a.setLatitude(r.latitude());
     a.setLongitude(r.longitude());
     a.setReceiverName(r.receiverName());
     a.setReceiverPhone(r.receiverPhone());
     a.setDefault(makeDefault);
     return AddressResponse.from(addressRepository.save(a));
 }

 public List<AddressResponse> list(Long userId) {
     return addressRepository.findByUserId(userId).stream()
             .map(AddressResponse::from).toList();
 }

 public AddressResponse get(Long userId, Long id) {
	    return addressRepository.findByIdAndUserId(id, userId)
	            .map(AddressResponse::from)
	            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}
}