package com.enterprise.aiplatform.model;

public record OverviewSnapshot(
        int projectCount,
        int requirementCount,
        int knowledgeCount,
        int runCount,
        int securityFindingCount
) {
}
