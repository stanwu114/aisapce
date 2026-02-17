package com.aicollaboration.dto.agent;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyzeBidRequest {
    
    @NotNull(message = "Project ID is required")
    private Long projectId;
    
    @Size(max = 2000, message = "Requirements must not exceed 2000 characters")
    private String requirements;
    
    @Size(max = 1000, message = "Customer context must not exceed 1000 characters")
    private String customerContext;
    
    @Size(max = 500, message = "Constraints must not exceed 500 characters")
    private String constraints;
    
    private Boolean includeRiskAnalysis;
    
    private Boolean includeResourceEstimation;
}
