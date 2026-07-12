package com.assetflow.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification extends BaseEntity {
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Employee recipient;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "is_read")
    private boolean read = false;
    private String referenceType; // "ALLOCATION", "MAINTENANCE", etc.
    private Long referenceId;
}
