package com.aicollaboration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * BiddingSources entity representing bidding information sources in the system
 */
@Entity
@Table(name = "bidding_sources")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiddingSources {

    @Id
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "url", length = 500)
    private String url;

    @Column(name = "type", nullable = false, length = 20)
    private String type;

    @Column(name = "region", length = 100)
    private String region;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "crawl_config", columnDefinition = "jsonb")
    private String crawlConfig;

    @Column(name = "last_crawl_at")
    private LocalDateTime lastCrawlAt;

    @Column(name = "crawl_interval")
    @Builder.Default
    private Integer crawlInterval = 3600;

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
