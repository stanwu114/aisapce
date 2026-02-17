package com.aicollaboration.dto.reminder;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReminderUpdateRequest {
    
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;
    
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;
    
    private LocalDateTime reminderTime;
    
    @Size(max = 50, message = "Priority must not exceed 50 characters")
    private String priority;
    
    @Size(max = 50, message = "Status must not exceed 50 characters")
    private String status;
    
    private Boolean isRecurring;
    
    @Size(max = 100, message = "Recurrence pattern must not exceed 100 characters")
    private String recurrencePattern;
}
