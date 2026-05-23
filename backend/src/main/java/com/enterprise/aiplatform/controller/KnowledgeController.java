package com.enterprise.aiplatform.controller;

import com.enterprise.aiplatform.dto.KnowledgeDocumentRequest;
import com.enterprise.aiplatform.model.KnowledgeDocument;
import com.enterprise.aiplatform.service.KnowledgeService;
import com.enterprise.aiplatform.service.ProjectService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/knowledge")
public class KnowledgeController {

    private final ProjectService projectService;
    private final KnowledgeService knowledgeService;

    public KnowledgeController(ProjectService projectService, KnowledgeService knowledgeService) {
        this.projectService = projectService;
        this.knowledgeService = knowledgeService;
    }

    @PostMapping
    public KnowledgeDocument add(
            @PathVariable String projectId,
            @Valid @RequestBody KnowledgeDocumentRequest request
    ) {
        projectService.get(projectId);
        return knowledgeService.add(projectId, request.title(), request.content(), request.tags());
    }

    @GetMapping
    public List<KnowledgeDocument> list(@PathVariable String projectId) {
        projectService.get(projectId);
        return knowledgeService.list(projectId);
    }
}
