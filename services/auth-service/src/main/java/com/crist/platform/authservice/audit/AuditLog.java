package com.crist.platform.authservice.audit;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String action;

    private UUID actorId;

    private String actorEmail;

    private String actorRole;

    @Column(nullable = false)
    private String service;

    private String resource;

    @Column(nullable = false)
    private String status;

    @Column(length = 2000)
    private String details;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
    }
}