package com.rememberme.dto;

import com.rememberme.entity.Role;

public record UserProfileResponse(
        Long userId,
        Long patientId,
        Long caregiverId,
        String username,
        String fullName,
        String email,
        Integer age,
        Role role,
        String preferredLanguage,
        String bloodGroup,
        String emergencyContact,
        String notes,
        String phone
) {}
