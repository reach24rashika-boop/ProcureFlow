package com.rashikayadav.procureflow.requests;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RequestResponse(UUID id, UUID requesterId, String requesterEmail, String title, String reason,
                              RequestStatus status, List<RequestLineResponse> lines, Decision decision,
                              UUID approverId, String approverEmail, String decisionComment, Instant decidedAt,
                              List<RequestAuditResponse> audit, Instant createdAt, Instant updatedAt,
                              Instant submittedAt, long version) {
    static RequestResponse from(PurchaseRequest request, ApprovalDecision decision, List<AuditEvent> audit) {
        return new RequestResponse(request.getId(), request.getRequester().getId(), request.getRequester().getEmail(), request.getTitle(), request.getReason(), request.getStatus(), request.getLines().stream().map(RequestLineResponse::from).toList(), decision == null ? null : decision.getDecision(), decision == null ? null : decision.getApprover().getId(), decision == null ? null : decision.getApprover().getEmail(), decision == null ? null : decision.getComment(), decision == null ? null : decision.getDecidedAt(), audit.stream().map(RequestAuditResponse::from).toList(), request.getCreatedAt(), request.getUpdatedAt(), request.getSubmittedAt(), request.getVersion());
    }
}
