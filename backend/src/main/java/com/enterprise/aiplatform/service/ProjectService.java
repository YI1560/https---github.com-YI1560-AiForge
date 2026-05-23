package com.enterprise.aiplatform.service;

import com.enterprise.aiplatform.dto.CreateProjectRequest;
import com.enterprise.aiplatform.model.Project;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class ProjectService {

    private final Map<String, Project> projects = new ConcurrentHashMap<>();

    public Project create(CreateProjectRequest request) {
        String id = UUID.randomUUID().toString();
        Instant now = Instant.now();
        String description = request.description() == null ? "" : request.description().trim();
        String owner = request.owner() == null || request.owner().isBlank() ? "unassigned" : request.owner().trim();
        Project project = new Project(id, request.name().trim(), description, owner, now, now);
        projects.put(id, project);
        return project;
    }

    public List<Project> list() {
        return projects.values().stream()
                .sorted(Comparator.comparing(Project::createdAt).reversed())
                .toList();
    }

    public Project get(String projectId) {
        Project project = projects.get(projectId);
        if (project == null) {
            throw new NoSuchElementException("Project not found: " + projectId);
        }
        return project;
    }
}
