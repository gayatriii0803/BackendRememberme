package com.rememberme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LinkPatientRequest(
        @NotBlank(message = "Enter the patient's username or email.")
        String patientIdentifier,

        @Size(max = 60, message = "Relationship label is too long.")
        String relationship
) {}
