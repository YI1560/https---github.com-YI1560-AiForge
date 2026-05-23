package com.enterprise.aiplatform.service;

import com.enterprise.aiplatform.model.KnowledgeDocument;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeService {

    private final Map<String, List<KnowledgeDocument>> documents = new ConcurrentHashMap<>();

    public KnowledgeDocument add(String projectId, String title, String content, List<String> tags) {
        String id = UUID.randomUUID().toString();
        List<String> safeTags = tags == null ? List.of() : List.copyOf(tags);
        KnowledgeDocument document = new KnowledgeDocument(
                id,
                projectId,
                title.trim(),
                content.trim(),
                safeTags,
                Instant.now()
        );
        documents.computeIfAbsent(projectId, key -> new ArrayList<>()).add(document);
        return document;
    }

    public List<KnowledgeDocument> list(String projectId) {
        if (projectId == null || projectId.isBlank()) {
            return documents.values().stream()
                    .flatMap(List::stream)
                    .toList();
        }
        return documents.getOrDefault(projectId, List.of());
    }

    public int countAll() {
        return documents.values().stream().mapToInt(List::size).sum();
    }
}
