package com.enterprise.aiplatform.model;

public record AgentStepResult(String stepName, StepStatus status, String detail) {
}
