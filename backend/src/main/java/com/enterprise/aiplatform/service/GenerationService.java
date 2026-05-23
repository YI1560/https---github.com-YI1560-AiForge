package com.enterprise.aiplatform.service;

import com.enterprise.aiplatform.model.GenerationPreview;
import com.enterprise.aiplatform.model.Requirement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class GenerationService {

    private final Map<String, List<GenerationPreview>> previews = new ConcurrentHashMap<>();

    public GenerationPreview preview(String projectId, Requirement requirement) {
        Set<String> services = new LinkedHashSet<>();
        services.add("project-core-service");
        String content = requirement.content().toLowerCase();
        if (content.contains("支付") || content.contains("payment")) {
            services.add("payment-service");
        }
        if (content.contains("订单") || content.contains("order")) {
            services.add("order-service");
        }
        if (content.contains("用户") || content.contains("user")) {
            services.add("identity-service");
        }
        if (content.contains("库存") || content.contains("inventory")) {
            services.add("inventory-service");
        }
        if (content.contains("网关") || content.contains("gateway")) {
            services.add("api-gateway");
        }

        List<String> artifacts = List.of(
                "OpenAPI 定义",
                "Dockerfile",
                "K8s 部署清单",
                "CI/CD 模板",
                "基础测试用例"
        );
        List<String> qualityGates = List.of(
                "单元测试覆盖率 ≥ 70%",
                "接口契约一致性检查",
                "基础安全扫描",
                "性能基线评估"
        );

        GenerationPreview preview = new GenerationPreview(
                UUID.randomUUID().toString(),
                projectId,
                new ArrayList<>(services),
                artifacts,
                qualityGates,
                Instant.now()
        );
        previews.computeIfAbsent(projectId, key -> new ArrayList<>()).add(preview);
        return preview;
    }

    public List<GenerationPreview> list(String projectId) {
        return previews.getOrDefault(projectId, List.of());
    }
}
