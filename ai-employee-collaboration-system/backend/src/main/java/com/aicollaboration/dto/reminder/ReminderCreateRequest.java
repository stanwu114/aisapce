package com.aicollaboration.dto.reminder;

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
public class ReminderCreateRequest {
    
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;
    
    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;
    
    @NotNull(message = "Reminder time is required")
    private LocalDateTime reminderTime;
    
    @NotBlank(message = "Related entity type is required")
    @Size(max = 50, message = "Related entity type must not exceed 50 characters")
    private String relatedEntityType;
    
    @NotNull(message = "Related entity ID is required")
    private Long relatedEntityId;
    
    @Size(max = 50, message = "Priority must not exceed 50 characters")
    private String priority;
    
    private Boolean isRecurring;
    
    @Size(max = 100, message = "Recurrence pattern must not exceed 100 characters")
    private String recurrencePattern;
}
