package com.enterprise.aiplatform.dto;

import com.enterprise.aiplatform.model.GenerationPreview;
import com.enterprise.aiplatform.model.Requirement;

public record RequirementIngestResponse(
        Requirement requirement,
        GenerationPreview preview
) {
}
