package com.enterprise.aiplatform.service;

import com.enterprise.aiplatform.model.Dependency;
import com.enterprise.aiplatform.model.SecurityFinding;
import com.enterprise.aiplatform.model.SecurityScanResult;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class SecurityScanService {

    private static final Map<String, Integer> SEVERITY_SCORE = Map.of(
            "critical", 4,
            "high", 3,
            "medium", 2,
            "low", 1
    );

    private final Map<String, List<SecurityScanResult>> scans = new ConcurrentHashMap<>();

    public SecurityScanResult scan(String projectId, List<Dependency> dependencies) {
        List<Dependency> safeDependencies = dependencies == null ? List.of() : List.copyOf(dependencies);
        List<SecurityFinding> findings = new ArrayList<>();
        for (Dependency dependency : safeDependencies) {
            String name = dependency.name() == null ? "" : dependency.name().toLowerCase();
            if (name.contains("log4j")) {
                findings.add(new SecurityFinding(
                        UUID.randomUUID().toString(),
                        dependency.name(),
                        "critical",
                        "CVE-2021-44228",
                        "Remote code execution risk in log4j."
                ));
            }
            if (name.contains("commons-collections")) {
                findings.add(new SecurityFinding(
                        UUID.randomUUID().toString(),
                        dependency.name(),
                        "high",
                        "CVE-2015-4852",
                        "Unsafe deserialization vector in commons-collections."
                ));
            }
            if (name.contains("struts")) {
                findings.add(new SecurityFinding(
                        UUID.randomUUID().toString(),
                        dependency.name(),
                        "high",
                        "CVE-2017-5638",
                        "Apache Struts multipart parser vulnerability."
                ));
            }
        }
        String overallRisk = resolveOverallRisk(findings);
        SecurityScanResult result = new SecurityScanResult(
                UUID.randomUUID().toString(),
                projectId,
                Instant.now(),
                safeDependencies,
                findings,
                overallRisk
        );
        scans.computeIfAbsent(projectId, key -> new ArrayList<>()).add(result);
        return result;
    }

    public List<SecurityScanResult> list(String projectId) {
        return scans.getOrDefault(projectId, List.of());
    }

    public int totalFindings() {
        return scans.values().stream()
                .flatMap(List::stream)
                .mapToInt(scan -> scan.findings().size())
                .sum();
    }

    private String resolveOverallRisk(List<SecurityFinding> findings) {
        if (findings.isEmpty()) {
            return "none";
        }
        int maxScore = findings.stream()
                .mapToInt(finding -> SEVERITY_SCORE.getOrDefault(finding.severity().toLowerCase(), 1))
                .max()
                .orElse(1);
        if (maxScore >= 4) {
            return "critical";
        }
        if (maxScore == 3) {
            return "high";
        }
        if (maxScore == 2) {
            return "medium";
        }
        return "low";
    }
}
