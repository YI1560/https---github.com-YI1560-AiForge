package com.enterprise.aiplatform.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record KnowledgeDocumentRequest(
        @NotBlank String title,
        @NotBlank String content,
        List<String> tags
) {
}
