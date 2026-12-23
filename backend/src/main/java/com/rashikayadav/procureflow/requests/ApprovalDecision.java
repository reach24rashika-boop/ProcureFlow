package com.rashikayadav.procureflow.requests;

import com.rashikayadav.procureflow.identity.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "approval_decisions")
public class ApprovalDecision {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "request_id", nullable = false, unique = true) private PurchaseRequest request;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "approver_id", nullable = false) private AppUser approver;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 8) private Decision decision;
    @Column(length = 1000) private String comment;
    @Column(name = "decided_at", nullable = false, updatable = false) private Instant decidedAt;
    protected ApprovalDecision() {}
    public ApprovalDecision(PurchaseRequest request, AppUser approver, Decision decision, String comment) { this.request = request; this.approver = approver; this.decision = decision; this.comment = comment; this.decidedAt = Instant.now(); }
    public Decision getDecision() { return decision; } public String getComment() { return comment; } public Instant getDecidedAt() { return decidedAt; } public AppUser getApprover() { return approver; }
}
