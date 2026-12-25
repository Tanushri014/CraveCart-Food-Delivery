package com.foodapp.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodapp.userservice.entity.User;

public interface UserRepository extends JpaRepository<User, Long>{
	
	
	boolean existsByEmail(String email);

}
