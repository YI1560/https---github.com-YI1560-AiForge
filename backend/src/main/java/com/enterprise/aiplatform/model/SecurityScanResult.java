package com.enterprise.aiplatform.model;

import java.time.Instant;
import java.util.List;

public record SecurityScanResult(
        String id,
        String projectId,
        Instant createdAt,
        List<Dependency> dependencies,
        List<SecurityFinding> findings,
        String overallRisk
) {
}
