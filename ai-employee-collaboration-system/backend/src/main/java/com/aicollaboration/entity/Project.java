package com.aicollaboration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.UUID;
import java.util.List;

/**
 * Project entity representing a sales/project in the system
 */
@Entity
@Table(name = "projects")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "code", length = 50)
    private String code;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "lead";

    @Column(name = "stage", length = 50)
    private String stage;

    @Column(name = "estimated_value", precision = 15, scale = 2)
    private BigDecimal estimatedValue;

    @Column(name = "contract_value", precision = 15, scale = 2)
    private BigDecimal contractValue;

    @Column(name = "bid_deadline")
    private LocalDateTime bidDeadline;

    @Column(name = "contract_date")
    private LocalDate contractDate;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "requirements", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String requirements;

    @Column(name = "tech_stack", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String techStack;

    @Column(name = "risk_assessment", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String riskAssessment;

    @Column(name = "tags", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    @Builder.Default
    private List<String> tags = List.of();

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (tags == null) {
            tags = List.of();
        }
    }

    public enum Status {
        LEAD, OPPORTUNITY, EXECUTION, COMPLETED, CANCELLED
    }
}
