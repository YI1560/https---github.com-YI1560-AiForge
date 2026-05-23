package com.enterprise.aiplatform.model;

import java.time.Instant;

public record ApiError(String code, String message, Instant timestamp) {
}
