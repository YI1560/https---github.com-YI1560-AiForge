package com.enterprise.aiplatform.model;

import java.time.Instant;

public record Project(
        String id,
        String name,
        String description,
        String owner,
        Instant createdAt,
        Instant updatedAt
) {
}
