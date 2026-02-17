package com.aicollaboration.dto.agent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BidAnalysisResultDTO {

    private int code;
    private String message;
    private BidAnalysisData data;
    private String model;
    private LocalDateTime generatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BidAnalysisData {
        private UUID id;
        private BasicInfo basicInfo;
        private Qualification qualification;
        private List<String> techRequirements;
        private List<ScoringCriterion> scoringCriteria;
        private List<String> keyRisks;
        private List<String> suggestions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BasicInfo {
        private String projectName;
        private String purchaser;
        private BigDecimal budget;
        private LocalDateTime deadline;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Qualification {
        private List<String> requirements;
        private String risk;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoringCriterion {
        private String dimension;
        private Integer score;
        private String detail;
    }
}
