package com.aicollaboration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Document entity representing files uploaded to the system
 */
@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "name", nullable = false, length = 300)
    private String name;

    @Column(name = "original_name", length = 300)
    private String originalName;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @Column(name = "file_path", nullable = false, length = 1000)
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "file_ext", length = 20)
    private String fileExt;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "content_text", columnDefinition = "text")
    private String contentText;

    @Column(name = "ai_analysis", columnDefinition = "jsonb")
    private String aiAnalysis;

    @Column(name = "ai_summary", columnDefinition = "text")
    private String aiSummary;

    @Column(name = "embedding")
    private float[] embedding;

    @Column(name = "version")
    @Builder.Default
    private Integer version = 1;

    @Column(name = "is_latest")
    @Builder.Default
    private Boolean isLatest = true;

    @Column(name = "parent_id")
    private UUID parentId;

    @Column(name = "tags", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> tags = List.of();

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
    }

    public enum Type {
        BID, SOLUTION, REPORT, CONTRACT, POLICY, OTHER
    }
}
