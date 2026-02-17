package com.aicollaboration.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InteractionCreateRequest {
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    
    private Long contactId;
    
    @NotBlank(message = "Interaction type is required")
    @Size(max = 50, message = "Interaction type must not exceed 50 characters")
    private String interactionType;
    
    @NotNull(message = "Interaction date is required")
    private LocalDateTime interactionDate;
    
    @NotBlank(message = "Summary is required")
    @Size(max = 500, message = "Summary must not exceed 500 characters")
    private String summary;
    
    @Size(max = 2000, message = "Details must not exceed 2000 characters")
    private String details;
    
    @Size(max = 100, message = "Outcome must not exceed 100 characters")
    private String outcome;
    
    @Size(max = 500, message = "Next steps must not exceed 500 characters")
    private String nextSteps;
}
