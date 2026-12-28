package com.rememberme.dto;

import com.rememberme.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Username is required.")
        @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "Username must be 3-20 letters, numbers, or underscores.")
        String username,

        @NotBlank(message = "Email is required.")
        @Email(message = "Please enter a valid email address.")
        @Size(max = 120)
        String email,

        @Size(max = 100, message = "Full name is too long.")
        String fullName,

        @NotNull(message = "Age is required.")
        @Min(value = 1, message = "Please enter a valid age.")
        @Max(value = 120, message = "Please enter a valid age.")
        Integer age,

        @NotNull(message = "Please choose Patient or Caregiver.")
        Role role,

        @NotBlank(message = "Password is required.")
        @Size(min = 6, max = 100, message = "Password must be at least 6 characters.")
        String password,

        @Size(max = 30)
        String phone
) {}
