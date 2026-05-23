package com.enterprise.aiplatform.dto;

import com.enterprise.aiplatform.model.Dependency;
import java.util.List;

public record DependencyScanRequest(
        List<Dependency> dependencies
) {
}
