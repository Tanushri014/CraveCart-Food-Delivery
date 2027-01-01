package com.foodapp.userservice.dto;
import enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name is too long") String name,
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    @Size(max = 150, message = "Email is too long") String email,
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters") String password,
    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "[0-9]{10}", message = "Enter a 10-digit phone number") String phone,
    @NotNull(message = "Select a role") Role role) {
}