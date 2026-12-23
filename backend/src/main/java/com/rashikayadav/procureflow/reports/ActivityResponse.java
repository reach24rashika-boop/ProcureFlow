package com.rashikayadav.procureflow.reports;
import java.time.Instant;
import java.util.UUID;
public record ActivityResponse(UUID id,UUID entityId,String actorEmail,String action,String summary,Instant createdAt){static ActivityResponse from(com.rashikayadav.procureflow.requests.AuditEvent e){return new ActivityResponse(e.getId(),e.getEntityId(),e.getActor().getEmail(),e.getAction(),e.getSafeSummary(),e.getCreatedAt());}}
