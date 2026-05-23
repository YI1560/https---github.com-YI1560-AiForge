package com.enterprise.aiplatform.model;

import java.time.Instant;
import java.util.List;

public record GenerationPreview(
        String id,
        String projectId,
        List<String> microservices,
        List<String> artifacts,
        List<String> qualityGates,
        Instant createdAt
) {
}
