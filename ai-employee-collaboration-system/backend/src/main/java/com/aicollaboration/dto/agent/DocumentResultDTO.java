package com.aicollaboration.dto.agent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResultDTO {

    private int code;
    private String message;
    private DocumentData data;
    private String model;
    private LocalDateTime generatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentData {
        private UUID id;
        private UUID projectId;
        private String templateType;
        private UUID analysisId;
        private String sectionType;
        private String sectionName;
        private String content;
        private List<String> keyPoints;
        private List<String> references;
    }
}
