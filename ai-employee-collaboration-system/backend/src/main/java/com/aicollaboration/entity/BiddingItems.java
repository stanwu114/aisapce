package com.aicollaboration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.UUID;

/**
 * BiddingItems entity representing bidding opportunity items in the system
 */
@Entity
@Table(name = "bidding_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiddingItems {

    @Id
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "source_id", nullable = false)
    private UUID sourceId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "project_name", length = 500)
    private String projectName;

    @Column(name = "purchaser", length = 300)
    private String purchaser;

    @Column(name = "agency", length = 300)
    private String agency;

    @Column(name = "budget", precision = 15, scale = 2)
    private BigDecimal budget;

    @Column(name = "bid_type", length = 50)
    private String bidType;

    @Column(name = "publish_date")
    private LocalDate publishDate;

    @Column(name = "deadline")
    private LocalDateTime deadline;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "industry", length = 100)
    private String industry;

    @Column(name = "url", length = 1000)
    private String url;

    @Column(name = "content", columnDefinition = "text")
    private String content;

    @Column(name = "ai_analysis", columnDefinition = "jsonb")
    private String aiAnalysis;

    @Column(name = "is_matched")
    @Builder.Default
    private Boolean isMatched = false;

    @Column(name = "is_read")
    @Builder.Default
    private Boolean isRead = false;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }
}
