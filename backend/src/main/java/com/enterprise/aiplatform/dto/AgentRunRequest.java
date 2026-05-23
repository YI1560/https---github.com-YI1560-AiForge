package com.enterprise.aiplatform.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record AgentRunRequest(
        @NotBlank String taskType,
        Map<String, String> payload
) {
}
