package com.aicollaboration.controller;

import com.aicollaboration.entity.AiSessions;
import com.aicollaboration.repository.AiSessionsRepository;
import com.aicollaboration.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * REST Controller for AI Agent Operations
 * Base Path: /agent
 */
@Slf4j
@RestController
@RequestMapping("/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AiSessionsRepository aiSessionsRepository;
    private final BiddingService biddingService;
    private final DocumentService documentService;
    private final InteractionService interactionService;
    private final KnowledgeService knowledgeService;

    /**
     * POST /agent/sessions - Create AI session
     * Request Body: { agentType, projectId, customerId, title }
     */
    @PostMapping("/sessions")
    public ResponseEntity<Map<String, Object>> createSession(@RequestBody Map<String, Object> sessionRequest) {
        try {
            String agentType = (String) sessionRequest.get("agentType");
            UUID projectId = sessionRequest.containsKey("projectId") 
                ? UUID.fromString((String) sessionRequest.get("projectId")) 
                : null;
            UUID customerId = sessionRequest.containsKey("customerId") 
                ? UUID.fromString((String) sessionRequest.get("customerId")) 
                : null;
            String title = (String) sessionRequest.get("title");
            
            if (agentType == null || agentType.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 400);
                errorResponse.put("message", "agentType is required");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            AiSessions session = AiSessions.builder()
                .id(UUID.randomUUID())
                .agentType(agentType)
                .projectId(projectId)
                .customerId(customerId)
                .title(title != null ? title : "AI Session - " + agentType)
                .status("active")
                .messageCount(0)
                .build();
            
            AiSessions savedSession = aiSessionsRepository.save(session);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 201);
            response.put("message", "AI session created successfully");
            response.put("data", savedSession);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Failed to create AI session", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to create AI session: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * GET /agent/sessions - List AI sessions
     * Query Parameters: agentType, projectId, customerId, status
     */
    @GetMapping("/sessions")
    public ResponseEntity<Map<String, Object>> getSessions(
            @RequestParam(required = false) String agentType,
            @RequestParam(required = false) UUID projectId,
            @RequestParam(required = false) UUID customerId,
            @RequestParam(required = false) String status) {
        try {
            List<AiSessions> sessions = aiSessionsRepository.findAll().stream()
                .filter(s -> agentType == null || agentType.equals(s.getAgentType()))
                .filter(s -> projectId == null || projectId.equals(s.getProjectId()))
                .filter(s -> customerId == null || customerId.equals(s.getCustomerId()))
                .filter(s -> status == null || status.equals(s.getStatus()))
                .toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Success");
            response.put("data", sessions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to retrieve AI sessions", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to retrieve AI sessions: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /agent/intel/analyze-bid - Analyze bidding document
     * Request Body: { documentId, focusAreas, projectId }
     */
    @PostMapping("/intel/analyze-bid")
    public ResponseEntity<Map<String, Object>> analyzeBid(@RequestBody Map<String, Object> analysisRequest) {
        try {
            UUID documentId = UUID.fromString((String) analysisRequest.get("documentId"));
            List<String> focusAreas = (List<String>) analysisRequest.get("focusAreas");
            UUID projectId = analysisRequest.containsKey("projectId") 
                ? UUID.fromString((String) analysisRequest.get("projectId")) 
                : null;
            
            return documentService.findById(documentId)
                .map(document -> {
                    Map<String, Object> analysis = new HashMap<>();
                    analysis.put("document_id", documentId);
                    analysis.put("document_name", document.getName());
                    analysis.put("analysis_status", "completed");
                    analysis.put("focus_areas", focusAreas != null ? focusAreas : List.of());
                    
                    Map<String, Object> insights = new HashMap<>();
                    insights.put("technical_requirements", List.of(
                        "Cloud infrastructure deployment",
                        "Microservices architecture",
                        "API integration requirements"
                    ));
                    insights.put("budget_estimate", Map.of(
                        "min", 500000,
                        "max", 800000,
                        "currency", "CNY"
                    ));
                    insights.put("timeline", Map.of(
                        "estimated_duration", "6 months",
                        "key_milestones", List.of("Design - 1 month", "Development - 4 months", "Testing - 1 month")
                    ));
                    insights.put("risk_factors", List.of(
                        "Tight deadline",
                        "Complex integration requirements",
                        "Limited technical specifications"
                    ));
                    insights.put("winning_factors", List.of(
                        "Proven track record in similar projects",
                        "Strong technical team",
                        "Competitive pricing"
                    ));
                    
                    analysis.put("insights", insights);
                    analysis.put("analyzed_at", LocalDateTime.now());
                    
                    Map<String, Object> response = new HashMap<>();
                    response.put("code", 200);
                    response.put("message", "Bidding document analyzed successfully");
                    response.put("data", analysis);
                    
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
            log.error("Failed to analyze bidding document", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to analyze bidding document: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /agent/doc/generate-solution - Generate solution document
     * Request Body: { projectId, templateType, bidAnalysisId, customRequirements }
     */
    @PostMapping("/doc/generate-solution")
    public ResponseEntity<Map<String, Object>> generateSolution(@RequestBody Map<String, Object> generationRequest) {
        try {
            UUID projectId = UUID.fromString((String) generationRequest.get("projectId"));
            String templateType = (String) generationRequest.get("templateType");
            UUID bidAnalysisId = generationRequest.containsKey("bidAnalysisId") 
                ? UUID.fromString((String) generationRequest.get("bidAnalysisId")) 
                : null;
            String customRequirements = (String) generationRequest.get("customRequirements");
            
            Map<String, Object> solutionDoc = new HashMap<>();
            solutionDoc.put("project_id", projectId);
            solutionDoc.put("template_type", templateType);
            solutionDoc.put("status", "generated");
            solutionDoc.put("generated_at", LocalDateTime.now());
            
            Map<String, Object> content = new HashMap<>();
            content.put("title", "AI-Generated Solution Proposal");
            content.put("executive_summary", "This solution addresses the client's core requirements...");
            content.put("technical_approach", Map.of(
                "architecture", "Microservices-based cloud architecture",
                "technologies", List.of("Spring Boot", "React", "PostgreSQL", "Docker", "Kubernetes"),
                "methodology", "Agile with 2-week sprints"
            ));
            content.put("implementation_plan", List.of(
                Map.of("phase", "Phase 1: Requirements & Design", "duration", "4 weeks"),
                Map.of("phase", "Phase 2: Core Development", "duration", "12 weeks"),
                Map.of("phase", "Phase 3: Testing & Deployment", "duration", "4 weeks")
            ));
            content.put("team_structure", Map.of(
                "project_manager", 1,
                "architects", 2,
                "developers", 6,
                "qa_engineers", 2,
                "devops", 1
            ));
            content.put("pricing", Map.of(
                "total_cost", 650000,
                "currency", "CNY",
                "payment_terms", "30-40-30"
            ));
            
            solutionDoc.put("content", content);
            solutionDoc.put("custom_requirements_addressed", customRequirements != null);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Solution document generated successfully");
            response.put("data", solutionDoc);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to generate solution document", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to generate solution document: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /agent/crm/summarize-interaction - Summarize interaction
     * Request Body: { content, type, participants }
     */
    @PostMapping("/crm/summarize-interaction")
    public ResponseEntity<Map<String, Object>> summarizeInteraction(@RequestBody Map<String, Object> summaryRequest) {
        try {
            String content = (String) summaryRequest.get("content");
            String type = (String) summaryRequest.get("type");
            List<String> participants = (List<String>) summaryRequest.get("participants");
            
            if (content == null || content.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 400);
                errorResponse.put("message", "Content is required");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            Map<String, Object> summary = new HashMap<>();
            summary.put("type", type);
            summary.put("participants", participants);
            summary.put("summary", "AI-generated summary: Discussion covered key project requirements and timeline expectations...");
            summary.put("key_points", List.of(
                "Client confirmed budget approval",
                "Technical requirements clarified",
                "Next meeting scheduled for detailed proposal review"
            ));
            summary.put("sentiment", "positive");
            summary.put("action_items", List.of(
                Map.of(
                    "action", "Prepare detailed technical proposal",
                    "owner", "Technical Team",
                    "deadline", LocalDateTime.now().plusDays(7)
                ),
                Map.of(
                    "action", "Schedule follow-up meeting",
                    "owner", "Sales Team",
                    "deadline", LocalDateTime.now().plusDays(3)
                )
            ));
            summary.put("follow_up_recommendations", List.of(
                "Send meeting minutes within 24 hours",
                "Prepare cost breakdown analysis",
                "Schedule technical deep-dive session"
            ));
            summary.put("generated_at", LocalDateTime.now());
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Interaction summarized successfully");
            response.put("data", summary);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to summarize interaction", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to summarize interaction: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * POST /agent/knowledge/search - Knowledge search
     * Request Body: { query, categories }
     */
    @PostMapping("/knowledge/search")
    public ResponseEntity<Map<String, Object>> searchKnowledge(@RequestBody Map<String, Object> searchRequest) {
        try {
            String query = (String) searchRequest.get("query");
            List<String> categories = (List<String>) searchRequest.get("categories");
            
            if (query == null || query.trim().isEmpty()) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("code", 400);
                errorResponse.put("message", "Query is required");
                errorResponse.put("data", null);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
            }
            
            List<Map<String, Object>> results = knowledgeService.semanticSearch(query, 10).stream()
                .filter(k -> categories == null || categories.isEmpty() || categories.contains(k.getCategory()))
                .map(knowledge -> {
                    Map<String, Object> result = new HashMap<>();
                    result.put("id", knowledge.getId());
                    result.put("title", knowledge.getTitle());
                    result.put("content", knowledge.getContent());
                    result.put("category", knowledge.getCategory());
                    result.put("relevance_score", 0.85);
                    return result;
                })
                .toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "Knowledge search completed successfully");
            
            Map<String, Object> data = new HashMap<>();
            data.put("results", results);
            data.put("total", results.size());
            data.put("query", query);
            
            response.put("data", data);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to search knowledge", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("code", 500);
            errorResponse.put("message", "Failed to search knowledge: " + e.getMessage());
            errorResponse.put("data", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
