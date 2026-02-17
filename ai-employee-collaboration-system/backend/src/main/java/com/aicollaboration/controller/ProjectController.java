package com.aicollaboration.controller;

import com.aicollaboration.entity.Project;
import com.aicollaboration.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * REST Controller for Project Management
 * Base Path: /projects
 */
@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    /**
     * GET /projects - Get all projects with optional filters
     * Query Parameters:
     * - status: Filter by project status
     * - customer_id: Filter by customer ID
     * - keyword: Search keyword for project name
     * - page, pageSize: Pagination (via Pageable)
     * - sort, order: Sorting options
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllProjects(
            @RequestParam(required = false) String status,
            @RequestParam(name = "customer_id", required = false) UUID customerId,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 20, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        try {
            List<Project> projects;
            
            // Apply filters
            if (customerId != null) {
                projects = projectService.findByCustomerId(customerId);
            } else if (status != null) {
                projects = projectService.findByStatusOrderedByDate(status);
            } else if (keyword != null && !keyword.trim().isEmpty()) {
                projects = projectService.searchByName(keyword);
            } else {
                projects = projectService.findAll();
            }
            
            // Manual pagination (in production, use Spring Data Pagination properly)
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), projects.size());
            List<Project> paginatedProjects = projects.subList(
                Math.min(start, projects.size()),
                Math.min(end, projects.size())
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            
            Map<String, Object> data = new HashMap<>();
            data.put("items", paginatedProjects);
            data.put("total", projects.size());
            data.put("page", pageable.getPageNumber());
            data.put("pageSize", pageable.getPageSize());
            
            response.put("data", data);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve projects: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /projects - Create a new project
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createProject(@RequestBody Project project) {
        try {
            Project createdProject = projectService.create(project);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 201);
            response.put("message", "Project created successfully");
            response.put("data", createdProject);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to create project: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /projects/{id} - Get project details
     * Includes related data: customer, documents, sessions
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProjectById(@PathVariable UUID id) {
        try {
            return projectService.findById(id)
                .map(project -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "Success");
                    
                    // In production, fetch related data (customer, documents, sessions)
                    // For now, return project with placeholder for related data
                    Map<String, Object> projectData = new HashMap<>();
                    projectData.put("project", project);
                    projectData.put("customer", null); // TODO: Fetch customer data
                    projectData.put("documents", List.of()); // TODO: Fetch related documents
                    projectData.put("sessions", List.of()); // TODO: Fetch AI sessions
                    
                    response.put("data", projectData);
                    
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("code", 404);
                    errorResponse.put("message", "Project not found");
                    errorResponse.put("data", null);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                });
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve project: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PUT /projects/{id} - Update a project
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProject(
            @PathVariable UUID id,
            @RequestBody Project project) {
        try {
            return projectService.update(id, project)
                .map(updatedProject -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "Project updated successfully");
                    response.put("data", updatedProject);
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("code", 404);
                    errorResponse.put("message", "Project not found");
                    errorResponse.put("data", null);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                });
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to update project: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * PATCH /projects/{id}/status - Update project status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateProjectStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> statusUpdate) {
        try {
            String status = statusUpdate.get("status");
            if (status == null || status.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 400);
                errorResponse.put("message", "Status is required");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            return projectService.updateStatus(id, status)
                .map(updatedProject -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "Project status updated successfully");
                    response.put("data", updatedProject);
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("code", 404);
                    errorResponse.put("message", "Project not found");
                    errorResponse.put("data", null);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                });
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to update project status: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
