package com.enterprise.aiplatform.service;

import com.enterprise.aiplatform.model.AgentRun;
import com.enterprise.aiplatform.model.AgentStepResult;
import com.enterprise.aiplatform.model.RunStatus;
import com.enterprise.aiplatform.model.StepStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class AgentRunService {

    private final Map<String, AgentRun> runs = new ConcurrentHashMap<>();

    public AgentRun startRun(String projectId, String taskType, Map<String, String> payload) {
        Instant now = Instant.now();
        List<AgentStepResult> steps = buildSteps(taskType);
        String summary = buildSummary(taskType, payload);
        AgentRun run = new AgentRun(
                UUID.randomUUID().toString(),
                projectId,
                taskType,
                RunStatus.SUCCEEDED,
                now,
                now,
                steps,
                summary
        );
        runs.put(run.id(), run);
        return run;
    }

    public AgentRun get(String runId) {
        AgentRun run = runs.get(runId);
        if (run == null) {
            throw new NoSuchElementException("Run not found: " + runId);
        }
        return run;
    }

    public List<AgentRun> listByProject(String projectId) {
        return runs.values().stream()
                .filter(run -> run.projectId().equals(projectId))
                .toList();
    }

    public int countAll() {
        return runs.size();
    }

    private List<AgentStepResult> buildSteps(String taskType) {
        List<AgentStepResult> steps = new ArrayList<>();
        if ("microservice_generation".equalsIgnoreCase(taskType)) {
            steps.add(new AgentStepResult("需求解析", StepStatus.SUCCEEDED, "完成需求要点抽取"));
            steps.add(new AgentStepResult("领域建模", StepStatus.SUCCEEDED, "生成领域模型与边界上下文"));
            steps.add(new AgentStepResult("代码生成", StepStatus.SUCCEEDED, "生成服务骨架与接口定义"));
            steps.add(new AgentStepResult("质量门禁", StepStatus.SUCCEEDED, "通过基础质量门禁"));
        } else if ("security_scan".equalsIgnoreCase(taskType)) {
            steps.add(new AgentStepResult("依赖收集", StepStatus.SUCCEEDED, "汇总依赖清单"));
            steps.add(new AgentStepResult("漏洞匹配", StepStatus.SUCCEEDED, "完成漏洞库匹配"));
            steps.add(new AgentStepResult("修复建议", StepStatus.SUCCEEDED, "输出升级建议"));
        } else if ("migration_plan".equalsIgnoreCase(taskType)) {
            steps.add(new AgentStepResult("现状分析", StepStatus.SUCCEEDED, "完成依赖与架构分析"));
            steps.add(new AgentStepResult("风险评估", StepStatus.SUCCEEDED, "识别迁移风险"));
            steps.add(new AgentStepResult("计划输出", StepStatus.SUCCEEDED, "生成迁移路线"));
        } else {
            steps.add(new AgentStepResult("任务执行", StepStatus.SUCCEEDED, "完成代理任务"));
        }
        return steps;
    }

    private String buildSummary(String taskType, Map<String, String> payload) {
        if ("microservice_generation".equalsIgnoreCase(taskType)) {
            return "生成微服务骨架并通过基础门禁";
        }
        if ("security_scan".equalsIgnoreCase(taskType)) {
            return "完成依赖漏洞匹配并输出修复建议";
        }
        if ("migration_plan".equalsIgnoreCase(taskType)) {
            return "输出迁移路线与风险清单";
        }
        if (payload != null && !payload.isEmpty()) {
            return "已处理参数：" + payload.keySet();
        }
        return "代理任务完成";
    }
}
