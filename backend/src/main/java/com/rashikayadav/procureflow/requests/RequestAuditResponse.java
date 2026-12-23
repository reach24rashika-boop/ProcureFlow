package com.rashikayadav.procureflow.requests;

import java.time.Instant;
import java.util.UUID;

public record RequestAuditResponse(UUID actorId, String actorEmail, String action, String summary, Instant createdAt) {
    static RequestAuditResponse from(AuditEvent event) { return new RequestAuditResponse(event.getActor().getId(), event.getActor().getEmail(), event.getAction(), event.getSafeSummary(), event.getCreatedAt()); }
}
