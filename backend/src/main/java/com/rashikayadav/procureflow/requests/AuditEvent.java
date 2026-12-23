package com.rashikayadav.procureflow.requests;

import com.rashikayadav.procureflow.identity.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "audit_events")
public class AuditEvent {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "actor_id", nullable = false, updatable = false) private AppUser actor;
    @Column(name = "entity_type", nullable = false, length = 40, updatable = false) private String entityType;
    @Column(name = "entity_id", nullable = false, updatable = false) private UUID entityId;
    @Column(nullable = false, length = 40, updatable = false) private String action;
    @Column(name = "safe_summary", nullable = false, length = 500, updatable = false) private String safeSummary;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt = Instant.now();
    protected AuditEvent() {}
    public AuditEvent(AppUser actor, UUID entityId, String action, String summary) { this.actor = actor; this.entityType = "PURCHASE_REQUEST"; this.entityId = entityId; this.action = action; this.safeSummary = summary; }
    public AppUser getActor() { return actor; } public String getAction() { return action; } public String getSafeSummary() { return safeSummary; } public Instant getCreatedAt() { return createdAt; }
    public UUID getId() { return id; } public UUID getEntityId() { return entityId; }
}
