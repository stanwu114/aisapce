package com.aicollaboration.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

/**
 * Reminders entity representing scheduled reminders in the system
 */
@Entity
@Table(name = "reminders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reminders {

    @Id
    @Column(name = "id", updatable = false)
    private UUID id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "type", nullable = false, length = 30)
    private String type;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "customer_id")
    private UUID customerId;

    @Column(name = "interaction_id")
    private UUID interactionId;

    @Column(name = "remind_at", nullable = false)
    private LocalDateTime remindAt;

    @Column(name = "repeat_type", length = 20)
    @Builder.Default
    private String repeatType = "none";

    @Column(name = "repeat_config", columnDefinition = "jsonb")
    private String repeatConfig;

    @Column(name = "priority", length = 20)
    @Builder.Default
    private String priority = "normal";

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "pending";

    @Column(name = "snoozed_until")
    private LocalDateTime snoozedUntil;

    @Column(name = "notification_channels", columnDefinition = "jsonb")
    @Builder.Default
    private List<String> notificationChannels = List.of("desktop");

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
        if (notificationChannels == null) {
            notificationChannels = List.of("desktop");
        }
    }

    public enum Type {
        FOLLOW_UP, DEADLINE, PAYMENT, MEETING, CUSTOM
    }

    public enum Status {
        PENDING, DONE, DISMISSED, SNOOZED
    }
}
