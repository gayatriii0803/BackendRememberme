package com.rememberme.dto;

import java.time.Instant;

public record LinkedPatientResponse(
        Long patientId,
        Long userId,
        String username,
        String fullName,
        String email,
        Integer age,
        String bloodGroup,
        String emergencyContact,
        String notes,
        String relationship,
        boolean primaryCaregiver,
        Instant linkedAt
) {}
