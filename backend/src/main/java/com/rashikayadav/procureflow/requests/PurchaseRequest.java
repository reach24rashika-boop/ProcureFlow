package com.rashikayadav.procureflow.requests;

import com.rashikayadav.procureflow.identity.AppUser;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity @Table(name = "purchase_requests")
public class PurchaseRequest {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "requester_id", nullable = false, updatable = false) private AppUser requester;
    @Column(nullable = false, length = 160) private String title;
    @Column(nullable = false, length = 2000) private String reason;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private RequestStatus status = RequestStatus.DRAFT;
    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY) private List<PurchaseRequestLine> lines = new ArrayList<>();
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @Column(name = "submitted_at") private Instant submittedAt;
    @Version private long version;

    protected PurchaseRequest() {}
    public PurchaseRequest(AppUser requester, String title, String reason) { this.requester = requester; this.title = title; this.reason = reason; }
    @PrePersist void insert() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate void updateTimestamp() { updatedAt = Instant.now(); }
    public void replace(String title, String reason) { this.title = title; this.reason = reason; lines.clear(); }
    public void addLine(PurchaseRequestLine line) { lines.add(line); line.attach(this); }
    public void submit() { status = RequestStatus.SUBMITTED; submittedAt = Instant.now(); }
    public void decide(Decision decision) { status = decision == Decision.APPROVE ? RequestStatus.APPROVED : RequestStatus.REJECTED; }
    public UUID getId() { return id; } public AppUser getRequester() { return requester; } public String getTitle() { return title; }
    public String getReason() { return reason; } public RequestStatus getStatus() { return status; } public List<PurchaseRequestLine> getLines() { return lines; }
    public Instant getCreatedAt() { return createdAt; } public Instant getUpdatedAt() { return updatedAt; } public Instant getSubmittedAt() { return submittedAt; } public long getVersion() { return version; }
}
