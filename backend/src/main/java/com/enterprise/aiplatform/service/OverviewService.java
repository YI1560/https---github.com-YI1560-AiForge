package com.enterprise.aiplatform.service;

import com.enterprise.aiplatform.model.OverviewSnapshot;
import org.springframework.stereotype.Service;

@Service
public class OverviewService {

    private final ProjectService projectService;
    private final RequirementService requirementService;
    private final KnowledgeService knowledgeService;
    private final AgentRunService agentRunService;
    private final SecurityScanService securityScanService;

    public OverviewService(
            ProjectService projectService,
            RequirementService requirementService,
            KnowledgeService knowledgeService,
            AgentRunService agentRunService,
            SecurityScanService securityScanService
    ) {
        this.projectService = projectService;
        this.requirementService = requirementService;
        this.knowledgeService = knowledgeService;
        this.agentRunService = agentRunService;
        this.securityScanService = securityScanService;
    }

    public OverviewSnapshot snapshot() {
        return new OverviewSnapshot(
                projectService.list().size(),
                requirementService.countAll(),
                knowledgeService.countAll(),
                agentRunService.countAll(),
                securityScanService.totalFindings()
        );
    }
}
