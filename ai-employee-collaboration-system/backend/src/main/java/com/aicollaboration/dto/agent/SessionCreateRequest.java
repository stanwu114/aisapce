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
public class SessionCreateRequest {
    
    @NotBlank(message = "Agent type is required")
    @Size(max = 50, message = "Agent type must not exceed 50 characters")
    private String agentType;
    
    @NotBlank(message = "Entity type is required")
    @Size(max = 50, message = "Entity type must not exceed 50 characters")
    private String entityType;
    
    @NotNull(message = "Entity ID is required")
    private Long entityId;
    
    @Size(max = 200, message = "Session title must not exceed 200 characters")
    private String sessionTitle;
    
    @Size(max = 1000, message = "Context must not exceed 1000 characters")
    private String context;
}
