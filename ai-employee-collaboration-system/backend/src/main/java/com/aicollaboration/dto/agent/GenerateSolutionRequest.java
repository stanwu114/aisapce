package com.aicollaboration.dto.agent;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenerateSolutionRequest {
    
    @NotNull(message = "Project ID is required")
    private Long projectId;
    
    @NotBlank(message = "Problem description is required")
    @Size(max = 2000, message = "Problem description must not exceed 2000 characters")
    private String problemDescription;
    
    @Size(max = 1000, message = "Technical requirements must not exceed 1000 characters")
    private String technicalRequirements;
    
    @Size(max = 500, message = "Budget constraints must not exceed 500 characters")
    private String budgetConstraints;
    
    @Size(max = 500, message = "Timeline constraints must not exceed 500 characters")
    private String timelineConstraints;
    
    private Boolean includeAlternatives;
    
    private Integer maxAlternatives = 3;
}
