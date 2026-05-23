package com.enterprise.aiplatform.model;

import java.time.Instant;
import java.util.List;

public record MigrationPlan(
        String id,
        String projectId,
        String sourceStack,
        String targetStack,
        List<String> steps,
        List<String> risks,
        Instant createdAt
) {
}
