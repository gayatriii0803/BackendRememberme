package com.rememberme.dto;

public record LinkedCaregiverResponse(
        Long caregiverId,
        Long userId,
        String username,
        String fullName,
        String email,
        String phone,
        String relationship,
        boolean primaryCaregiver
) {}
