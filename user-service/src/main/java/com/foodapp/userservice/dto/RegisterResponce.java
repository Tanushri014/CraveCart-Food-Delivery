package com.foodapp.userservice.dto;

import enums.Role;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public class RegisterResponce {
	private String id;
	private String name;
	   
    private String email;
    
    private String phone;
   
    private Role role;
}
