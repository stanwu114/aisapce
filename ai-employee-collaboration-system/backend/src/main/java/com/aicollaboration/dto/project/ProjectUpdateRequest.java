package com.aicollaboration.dto.project;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectUpdateRequest {
    
    @Size(max = 200, message = "Project name must not exceed 200 characters")
    private String projectName;
    
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;
    
    private BigDecimal estimatedValue;
    
    private LocalDate expectedStartDate;
    
    private LocalDate expectedEndDate;
    
    @Size(max = 50, message = "Status must not exceed 50 characters")
    private String status;
    
    @Size(max = 100, message = "Priority must not exceed 100 characters")
    private String priority;
    
    private LocalDate actualStartDate;
    
    private LocalDate actualEndDate;
}
