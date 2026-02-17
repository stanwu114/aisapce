package com.aicollaboration.controller;

import com.aicollaboration.entity.Reminders;
import com.aicollaboration.service.ReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Reminder Management
 * Base Path: /reminders
 */
@RestController
@RequestMapping("/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    /**
     * GET /reminders - Get all reminders with optional filters
     * Query Parameters: project_id, customer_id, status
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllReminders(
            @RequestParam(name = "project_id", required = false) UUID projectId,
            @RequestParam(name = "customer_id", required = false) UUID customerId,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = "remindAt", direction = Sort.Direction.ASC) Pageable pageable) {
        
        try {
            List<Reminders> reminders;
            
            if (projectId != null) {
                reminders = reminderService.findByProjectId(projectId);
            } else if (customerId != null) {
                reminders = reminderService.findByCustomerId(customerId);
            } else if (status != null) {
                reminders = reminderService.findByStatus(status);
            } else {
                reminders = reminderService.findAll();
            }
            
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), reminders.size());
            List<Reminders> paginatedReminders = reminders.subList(
                Math.min(start, reminders.size()),
                Math.min(end, reminders.size())
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            
            Map<String, Object> data = new HashMap<>();
            data.put("items", paginatedReminders);
            data.put("total", reminders.size());
            data.put("page", pageable.getPageNumber());
            data.put("pageSize", pageable.getPageSize());
            
            response.put("data", data);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve reminders: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /reminders/today - Get today's reminders
     */
    @GetMapping("/today")
    public ResponseEntity<Map<String, Object>> getTodayReminders() {
        try {
            LocalDateTime startOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
            LocalDateTime endOfDay = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
            
            List<Reminders> todayReminders = reminderService.findAll().stream()
                .filter(r -> r.getRemindAt() != null)
                .filter(r -> !r.getRemindAt().isBefore(startOfDay) && !r.getRemindAt().isAfter(endOfDay))
                .filter(r -> "PENDING".equals(r.getStatus()))
                .toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            response.put("data", todayReminders);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve today's reminders: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /reminders - Create a new reminder
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createReminder(@RequestBody Reminders reminder) {
        try {
            Reminders createdReminder = reminderService.create(reminder);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 201);
            response.put("message", "Reminder created successfully");
            response.put("data", createdReminder);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to create reminder: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PATCH /reminders/{id}/complete - Mark reminder as done
     */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<Map<String, Object>> completeReminder(@PathVariable UUID id) {
        try {
            return reminderService.markAsDone(id)
                .map(completedReminder -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "Reminder marked as done");
                    response.put("data", completedReminder);
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("code", 404);
                    errorResponse.put("message", "Reminder not found");
                    errorResponse.put("data", null);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                });
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to complete reminder: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
