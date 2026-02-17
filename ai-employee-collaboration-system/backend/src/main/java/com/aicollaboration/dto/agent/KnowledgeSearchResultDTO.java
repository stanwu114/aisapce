package com.aicollaboration.dto.agent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeSearchResultDTO {

    private int code;
    private String message;
    private KnowledgeData data;
    private String model;
    private LocalDateTime generatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KnowledgeData {
        private List<KnowledgeItem> items;
        private Integer total;
        private String query;
        private Map<String, Object> context;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KnowledgeItem {
        private UUID id;
        private String title;
        private String summary;
        private String category;
        private Double score;
        private String highlight;
    }
}
