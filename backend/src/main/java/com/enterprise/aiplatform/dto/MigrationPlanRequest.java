package com.enterprise.aiplatform.dto;

import jakarta.validation.constraints.NotBlank;

public record MigrationPlanRequest(
        @NotBlank String sourceStack,
        @NotBlank String targetStack,
        String summary
) {
}
