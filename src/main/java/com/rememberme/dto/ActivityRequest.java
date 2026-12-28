package com.rememberme.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ActivityRequest(
        @NotBlank(message = "Activity title is required.")
        @Size(max = 120, message = "Title must be 120 characters or fewer.")
        String title,

        @NotBlank(message = "Time is required (HH:mm).")
        @Pattern(regexp = "^([01]?\\d|2[0-3]):[0-5]\\d$", message = "Time must be 24h HH:mm (e.g. 08:30).")
        String scheduledTime,

        @Size(max = 40)
        String icon,

        @Size(max = 255)
        String notes
) {}
