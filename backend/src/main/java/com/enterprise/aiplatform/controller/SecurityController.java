package com.enterprise.aiplatform.controller;

import com.enterprise.aiplatform.dto.DependencyScanRequest;
import com.enterprise.aiplatform.model.SecurityScanResult;
import com.enterprise.aiplatform.service.ProjectService;
import com.enterprise.aiplatform.service.SecurityScanService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/security")
public class SecurityController {

    private final ProjectService projectService;
    private final SecurityScanService securityScanService;

    public SecurityController(ProjectService projectService, SecurityScanService securityScanService) {
        this.projectService = projectService;
        this.securityScanService = securityScanService;
    }

    @PostMapping("/scan")
    public SecurityScanResult scan(
            @PathVariable String projectId,
            @Valid @RequestBody DependencyScanRequest request
    ) {
        projectService.get(projectId);
        return securityScanService.scan(projectId, request.dependencies());
    }

    @GetMapping("/scans")
    public List<SecurityScanResult> list(@PathVariable String projectId) {
        projectService.get(projectId);
        return securityScanService.list(projectId);
    }
}
