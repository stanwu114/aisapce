package com.aicollaboration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

/**
 * Customer entity representing a client or customer in the system
 */
@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "short_name", length = 100)
    private String shortName;

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @Column(name = "industry", length = 100)
    private String industry;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "address", length = 500)
    private String address;

    @Column(name = "level", length = 20)
    @Builder.Default
    private String level = "normal";

    @Column(name = "org_structure", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String orgStructure;

    @Column(name = "relationship_score")
    @Builder.Default
    private Integer relationshipScore = 50;

    @Column(name = "tags", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    private List<String> tags = List.of();

    @Column(name = "notes", columnDefinition = "text")
    private String notes;

    @Column(name = "website", length = 500)
    private String website;

    @Column(name = "last_contact_at")
    private LocalDateTime lastContactAt;

    @Column(name = "next_follow_up_at")
    private LocalDateTime nextFollowUpAt;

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
        if (tags == null) {
            tags = List.of();
        }
        if (relationshipScore == null) {
            relationshipScore = 50;
        }
    }

    public enum Type {
        GOVERNMENT, ENTERPRISE, OTHER
    }

    public enum Level {
        KEY, NORMAL, POTENTIAL
    }
}
