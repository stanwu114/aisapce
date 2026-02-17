package com.aicollaboration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

/**
 * Interaction entity representing customer/contact interactions in the system
 */
@Entity
@Table(name = "interactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Interaction {

    @Id
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "contact_ids", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    private List<String> contactIds = List.of();

    @Column(name = "type", nullable = false, length = 30)
    private String type;

    @Column(name = "subject", length = 300)
    private String subject;

    @Column(name = "content", columnDefinition = "text")
    private String content;

    @Column(name = "summary", columnDefinition = "text")
    private String summary;

    @Column(name = "key_points", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String keyPoints;

    @Column(name = "sentiment", length = 20)
    private String sentiment;

    @Column(name = "next_actions", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String nextActions;

    @Column(name = "next_action_at")
    private LocalDateTime nextActionAt;

    @Column(name = "interaction_at", nullable = false)
    private LocalDateTime interactionAt;

    @Column(name = "duration")
    private Integer duration;

    @Column(name = "location", length = 200)
    private String location;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (contactIds == null) {
            contactIds = List.of();
        }
    }

    public enum Type {
        CALL, MEETING, EMAIL, WECHAT, VISIT, OTHER
    }
}
