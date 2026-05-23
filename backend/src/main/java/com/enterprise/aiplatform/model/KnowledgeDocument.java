package com.enterprise.aiplatform.model;

import java.time.Instant;
import java.util.List;

public record KnowledgeDocument(
        String id,
        String projectId,
        String title,
        String content,
        List<String> tags,
        Instant createdAt
) {
}
