package com.enterprise.aiplatform.model;

public record SecurityFinding(
        String id,
        String dependencyName,
        String severity,
        String cve,
        String description
) {
}
