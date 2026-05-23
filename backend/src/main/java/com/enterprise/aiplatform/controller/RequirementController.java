package com.enterprise.aiplatform.controller;

import com.enterprise.aiplatform.dto.RequirementIngestRequest;
import com.enterprise.aiplatform.dto.RequirementIngestResponse;
import com.enterprise.aiplatform.model.GenerationPreview;
import com.enterprise.aiplatform.model.Requirement;
import com.enterprise.aiplatform.service.GenerationService;
import com.enterprise.aiplatform.service.ProjectService;
import com.enterprise.aiplatform.service.RequirementService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/requirements")
public class RequirementController {

    private final ProjectService projectService;
    private final RequirementService requirementService;
    private final GenerationService generationService;

    public RequirementController(
            ProjectService projectService,
            RequirementService requirementService,
            GenerationService generationService
    ) {
        this.projectService = projectService;
        this.requirementService = requirementService;
        this.generationService = generationService;
    }

    @PostMapping
    public RequirementIngestResponse ingest(
            @PathVariable String projectId,
            @Valid @RequestBody RequirementIngestRequest request
    ) {
        projectService.get(projectId);
        Requirement requirement = requirementService.ingest(projectId, request.content(), request.format());
        GenerationPreview preview = generationService.preview(projectId, requirement);
        return new RequirementIngestResponse(requirement, preview);
    }

    @GetMapping
    public List<Requirement> list(@PathVariable String projectId) {
        projectService.get(projectId);
        return requirementService.list(projectId);
    }
}
