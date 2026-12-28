package com.rememberme.dto;

import com.rememberme.entity.MemoryCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MemoryRequest(
        @NotNull(message = "Memory category is required.")
        MemoryCategory category,

        @NotBlank(message = "Title or name is required.")
        @Size(max = 120, message = "Title must be 120 characters or fewer.")
        String title,

        @Size(max = 160, message = "Subtitle is too long.")
        String subtitle,

        @Size(max = 2000, message = "Story must be 2000 characters or fewer.")
        String story,

        @Size(max = 16)
        String emoji
) {}
