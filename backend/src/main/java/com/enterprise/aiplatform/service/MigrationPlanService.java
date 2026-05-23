package com.enterprise.aiplatform.service;

import com.enterprise.aiplatform.model.MigrationPlan;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class MigrationPlanService {

    private final Map<String, List<MigrationPlan>> plans = new ConcurrentHashMap<>();

    public MigrationPlan create(String projectId, String sourceStack, String targetStack, String summary) {
        List<String> steps = List.of(
                "收集依赖与接口清单",
                "生成调用图与领域边界",
                "评估替换组件与适配层",
                "分阶段迁移与灰度验证",
                "回归测试与性能复核"
        );
        List<String> risks = List.of(
                "核心接口兼容性风险",
                "数据迁移一致性风险",
                "历史脚本与批处理适配风险"
        );
        if (summary != null && !summary.isBlank()) {
            risks = List.of(summary.trim());
        }
        MigrationPlan plan = new MigrationPlan(
                UUID.randomUUID().toString(),
                projectId,
                sourceStack.trim(),
                targetStack.trim(),
                steps,
                risks,
                Instant.now()
        );
        plans.computeIfAbsent(projectId, key -> new java.util.ArrayList<>()).add(plan);
        return plan;
    }

    public List<MigrationPlan> list(String projectId) {
        return plans.getOrDefault(projectId, List.of());
    }
}
