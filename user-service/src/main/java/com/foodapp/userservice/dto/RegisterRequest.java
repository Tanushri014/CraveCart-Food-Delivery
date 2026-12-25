package com.foodapp.userservice.dto;

import enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record RegisterRequest(
     @NotBlank String name,
     @NotBlank @Email String email,
     @NotBlank @Size(min = 8) String password,
     @NotBlank String phone,
     @NotNull Role role) {
}