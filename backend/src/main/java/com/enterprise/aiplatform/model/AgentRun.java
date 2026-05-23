package com.enterprise.aiplatform.model;

import java.time.Instant;
import java.util.List;

public record AgentRun(
        String id,
        String projectId,
        String taskType,
        RunStatus status,
        Instant startedAt,
        Instant finishedAt,
        List<AgentStepResult> steps,
        String outputSummary
) {
}
