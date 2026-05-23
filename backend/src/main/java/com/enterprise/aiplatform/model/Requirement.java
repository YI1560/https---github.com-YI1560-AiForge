package com.enterprise.aiplatform.model;

import java.time.Instant;

public record Requirement(
        String id,
        String projectId,
        String content,
        String format,
        Instant createdAt
) {
}
