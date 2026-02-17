package com.aicollaboration.dto.agent;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SummarizeInteractionRequest {
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    
    private LocalDateTime startDate;
    
    private LocalDateTime endDate;
    
    @Size(max = 100, message = "Interaction type must not exceed 100 characters")
    private String interactionType;
    
    private Boolean includeKeyPoints;
    
    private Boolean includeActionItems;
    
    private Boolean includeSentimentAnalysis;
    
    @Size(max = 500, message = "Focus areas must not exceed 500 characters")
    private String focusAreas;
}
