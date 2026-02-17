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
public class InteractionSummaryDTO {

    private int code;
    private String message;
    private InteractionData data;
    private String model;
    private LocalDateTime generatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InteractionData {
        private UUID id;
        private String type;
        private List<String> participants;
        private String summary;
        private List<String> keyPoints;
        private String sentiment;
        private List<Map<String, Object>> nextActions;
        private List<String> followUpRecommendations;
    }
}
