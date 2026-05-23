package com.enterprise.aiplatform.controller;

import com.enterprise.aiplatform.dto.AgentRunRequest;
import com.enterprise.aiplatform.model.AgentRun;
import com.enterprise.aiplatform.service.AgentRunService;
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
@RequestMapping("/api/projects/{projectId}/agent-runs")
public class AgentRunController {

    private final ProjectService projectService;
    private final AgentRunService agentRunService;

    public AgentRunController(ProjectService projectService, AgentRunService agentRunService) {
        this.projectService = projectService;
        this.agentRunService = agentRunService;
    }

    @PostMapping
    public AgentRun start(
            @PathVariable String projectId,
            @Valid @RequestBody AgentRunRequest request
    ) {
        projectService.get(projectId);
        return agentRunService.startRun(projectId, request.taskType(), request.payload());
    }

    @GetMapping
    public List<AgentRun> list(@PathVariable String projectId) {
        projectService.get(projectId);
        return agentRunService.listByProject(projectId);
    }

    @GetMapping("/{runId}")
    public AgentRun get(@PathVariable String projectId, @PathVariable String runId) {
        projectService.get(projectId);
        AgentRun run = agentRunService.get(runId);
        if (!run.projectId().equals(projectId)) {
            throw new IllegalArgumentException("Run does not belong to project.");
        }
        return run;
    }
}
