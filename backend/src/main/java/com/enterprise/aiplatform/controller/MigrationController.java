package com.enterprise.aiplatform.controller;

import com.enterprise.aiplatform.dto.MigrationPlanRequest;
import com.enterprise.aiplatform.model.MigrationPlan;
import com.enterprise.aiplatform.service.MigrationPlanService;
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
@RequestMapping("/api/projects/{projectId}/migration")
public class MigrationController {

    private final ProjectService projectService;
    private final MigrationPlanService migrationPlanService;

    public MigrationController(ProjectService projectService, MigrationPlanService migrationPlanService) {
        this.projectService = projectService;
        this.migrationPlanService = migrationPlanService;
    }

    @PostMapping("/plan")
    public MigrationPlan create(
            @PathVariable String projectId,
            @Valid @RequestBody MigrationPlanRequest request
    ) {
        projectService.get(projectId);
        return migrationPlanService.create(
                projectId,
                request.sourceStack(),
                request.targetStack(),
                request.summary()
        );
    }

    @GetMapping("/plans")
    public List<MigrationPlan> list(@PathVariable String projectId) {
        projectService.get(projectId);
        return migrationPlanService.list(projectId);
    }
}
