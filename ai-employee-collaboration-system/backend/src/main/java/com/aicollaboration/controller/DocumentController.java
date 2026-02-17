package com.aicollaboration.controller;

import com.aicollaboration.entity.Document;
import com.aicollaboration.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Document Management
 * Base Path: /documents
 */
@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    /**
     * POST /documents/upload - Upload document (multipart/form-data)
     * Form Parameters: file, project_id, customer_id, type
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "project_id", required = false) UUID projectId,
            @RequestParam(name = "customer_id", required = false) UUID customerId,
            @RequestParam(required = false) String type) {
        try {
            if (file.isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 400);
                errorResponse.put("message", "File is required");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            Document uploadedDocument = documentService.uploadDocument(file, projectId, customerId, type);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 201);
            response.put("message", "Document uploaded successfully");
            response.put("data", uploadedDocument);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to upload document: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /documents - Get all documents with optional filters
     * Query Parameters: project_id, customer_id, type
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllDocuments(
            @RequestParam(name = "project_id", required = false) UUID projectId,
            @RequestParam(name = "customer_id", required = false) UUID customerId,
            @RequestParam(required = false) String type,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        try {
            List<Document> documents;
            
            if (projectId != null) {
                documents = documentService.findByProjectId(projectId);
            } else if (customerId != null) {
                documents = documentService.findByCustomerId(customerId);
            } else if (type != null) {
                documents = documentService.findByType(type);
            } else {
                documents = documentService.findAll();
            }
            
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), documents.size());
            List<Document> paginatedDocuments = documents.subList(
                Math.min(start, documents.size()),
                Math.min(end, documents.size())
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            
            Map<String, Object> data = new HashMap<>();
            data.put("items", paginatedDocuments);
            data.put("total", documents.size());
            data.put("page", pageable.getPageNumber());
            data.put("pageSize", pageable.getPageSize());
            
            response.put("data", data);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve documents: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /documents/{id} - Get document details
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getDocumentById(@PathVariable UUID id) {
        try {
            return documentService.findById(id)
                .map(document -> {
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "Success");
                    response.put("data", document);
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("code", 404);
                    errorResponse.put("message", "Document not found");
                    errorResponse.put("data", null);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                });
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve document: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /documents/{id}/analyze - Request AI analysis for document
     */
    @PostMapping("/{id}/analyze")
    public ResponseEntity<Map<String, Object>> analyzeDocument(@PathVariable UUID id) {
        try {
            return documentService.findById(id)
                .map(document -> {
                    documentService.analyzeDocumentAsync(id);
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "AI analysis started");
                    
                    Map<String, Object> data = new HashMap<>();
                    data.put("document_id", id);
                    data.put("status", "processing");
                    
                    response.put("data", data);
                    
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    Map<String, Object> errorResponse = new HashMap<>();
                    errorResponse.put("code", 404);
                    errorResponse.put("message", "Document not found");
                    errorResponse.put("data", null);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
                });
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to start AI analysis: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
