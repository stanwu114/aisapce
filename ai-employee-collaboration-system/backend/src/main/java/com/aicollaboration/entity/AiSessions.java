package com.aicollaboration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * AiSessions entity representing AI conversation sessions in the system
 */
@Entity
@Table(name = "ai_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiSessions {

    @Id
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "agent_type", nullable = false, length = 30)
    private String agentType;

    @Column(name = "title", length = 200)
    private String title;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "document_id")
    private UUID documentId;

    @Column(name = "context", columnDefinition = "jsonb")
    private String context;

    @Column(name = "summary", columnDefinition = "text")
    private String summary;

    @Column(name = "message_count")
    @Builder.Default
    private Integer messageCount = 0;

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "active";

    @Column(name = "last_message_at")
    private LocalDateTime lastMessageAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    public enum AgentType {
        INTEL, DOC, CRM, KNOWLEDGE
    }
}
