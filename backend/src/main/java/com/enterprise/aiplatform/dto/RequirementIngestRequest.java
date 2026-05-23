package com.enterprise.aiplatform.dto;

import jakarta.validation.constraints.NotBlank;

public record RequirementIngestRequest(
        @NotBlank String content,
        String format
) {
}
