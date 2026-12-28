package com.rememberme.dto;

import com.rememberme.entity.MemoryCategory;
import java.time.Instant;

public record MemoryResponse(
        Long id,
        Long patientId,
        MemoryCategory category,
        String title,
        String subtitle,
        String story,
        String emoji,
        String photoUrl,
        Instant createdAt,
        Instant updatedAt
) {}
