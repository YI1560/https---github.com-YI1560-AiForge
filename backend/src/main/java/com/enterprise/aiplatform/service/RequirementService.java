package com.enterprise.aiplatform.service;

import com.enterprise.aiplatform.model.Requirement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class RequirementService {

    private final Map<String, List<Requirement>> requirements = new ConcurrentHashMap<>();

    public Requirement ingest(String projectId, String content, String format) {
        String requirementId = UUID.randomUUID().toString();
        String normalizedContent = content == null ? "" : content.trim();
        String normalizedFormat = format == null || format.isBlank() ? "text" : format.trim();
        Requirement requirement = new Requirement(requirementId, projectId, normalizedContent, normalizedFormat, Instant.now());
        requirements.computeIfAbsent(projectId, key -> new ArrayList<>()).add(requirement);
        return requirement;
    }

    public List<Requirement> list(String projectId) {
        return requirements.getOrDefault(projectId, List.of());
    }

    public int countAll() {
        return requirements.values().stream().mapToInt(List::size).sum();
    }
}
