package com.rememberme.dto;

import java.time.Instant;

public record ActivityResponse(
        Long id,
        Long patientId,
        String title,
        String scheduledTime,
        String icon,
        boolean completed,
        Instant completedAt,
        String notes
) {}
