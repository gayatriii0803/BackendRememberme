package com.rememberme.dto;

import jakarta.validation.constraints.Size;

public record PatientProfileUpdateRequest(
        @Size(max = 10, message = "Blood group is too long.")
        String bloodGroup,

        @Size(max = 150, message = "Emergency contact is too long.")
        String emergencyContact,

        @Size(max = 1000, message = "Notes are too long.")
        String notes
) {}
