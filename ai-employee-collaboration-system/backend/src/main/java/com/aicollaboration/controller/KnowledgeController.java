package com.aicollaboration.controller;

import com.aicollaboration.entity.Knowledge;
import com.aicollaboration.service.KnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * REST Controller for Knowledge Management
 * Base Path: /knowledge
 */
@RestController
@RequestMapping("/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    /**
     * GET /knowledge - Get all knowledge with optional filters
     * Query Parameters: category, tags
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllKnowledge(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String tags,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        
        try {
            List<Knowledge> knowledgeList = knowledgeService.findAll();
            
            if (category != null && !category.trim().isEmpty()) {
                knowledgeList = knowledgeList.stream()
                    .filter(k -> category.equals(k.getCategory()))
                    .toList();
            }
            
            if (tags != null && !tags.trim().isEmpty()) {
                Set<String> tagSet = new HashSet<>(Arrays.asList(tags.split(",")));
                knowledgeList = knowledgeList.stream()
                    .filter(k -> k.getTags() != null && !Collections.disjoint(Arrays.asList(k.getTags()), tagSet))
                    .toList();
            }
            
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), knowledgeList.size());
            List<Knowledge> paginatedKnowledge = knowledgeList.subList(
                Math.min(start, knowledgeList.size()),
                Math.min(end, knowledgeList.size())
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            
            Map<String, Object> data = new HashMap<>();
            data.put("items", paginatedKnowledge);
            data.put("total", knowledgeList.size());
            data.put("page", pageable.getPageNumber());
            data.put("pageSize", pageable.getPageSize());
            
            response.put("data", data);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve knowledge: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /knowledge - Create new knowledge entry
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createKnowledge(@RequestBody Knowledge knowledge) {
        try {
            Knowledge createdKnowledge = knowledgeService.create(knowledge);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 201);
            response.put("message", "Knowledge created successfully");
            response.put("data", createdKnowledge);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to create knowledge: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /knowledge/semantic-search - Semantic search for knowledge
     * Request Body: { query, categories, limit, minScore }
     */
    @PostMapping("/semantic-search")
    public ResponseEntity<Map<String, Object>> semanticSearch(
            @RequestBody Map<String, Object> searchRequest) {
        try {
            String query = (String) searchRequest.get("query");
            List<String> categories = (List<String>) searchRequest.get("categories");
            Integer limit = searchRequest.containsKey("limit") 
                ? (Integer) searchRequest.get("limit") 
                : 10;
            Double minScore = searchRequest.containsKey("minScore") 
                ? ((Number) searchRequest.get("minScore")).doubleValue() 
                : 0.7;
            
            if (query == null || query.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 400);
                errorResponse.put("message", "Query is required");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            List<Knowledge> results = knowledgeService.semanticSearchWithThreshold(
                query, 
                minScore.floatValue(), 
                limit
            );
            
            if (categories != null && !categories.isEmpty()) {
                results = results.stream()
                    .filter(k -> categories.contains(k.getCategory()))
                    .toList();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            
            Map<String, Object> data = new HashMap<>();
            data.put("results", results);
            data.put("total", results.size());
            data.put("query", query);
            
            response.put("data", data);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to perform semantic search: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
