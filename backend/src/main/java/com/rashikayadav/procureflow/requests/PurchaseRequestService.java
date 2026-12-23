package com.rashikayadav.procureflow.requests;

import com.rashikayadav.procureflow.catalogue.Product;
import com.rashikayadav.procureflow.catalogue.ProductRepository;
import com.rashikayadav.procureflow.common.ConflictException;
import com.rashikayadav.procureflow.common.NotFoundException;
import com.rashikayadav.procureflow.identity.AppUser;
import com.rashikayadav.procureflow.identity.AppUserPrincipal;
import com.rashikayadav.procureflow.identity.AppUserRepository;
import com.rashikayadav.procureflow.identity.Role;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class PurchaseRequestService {
    private final PurchaseRequestRepository requests;
    private final AppUserRepository users;
    private final ProductRepository products;
    private final ApprovalDecisionRepository decisions;
    private final AuditEventRepository audit;
    public PurchaseRequestService(PurchaseRequestRepository requests, AppUserRepository users, ProductRepository products, ApprovalDecisionRepository decisions, AuditEventRepository audit) {
        this.requests = requests; this.users = users; this.products = products; this.decisions = decisions; this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Page<RequestResponse> list(AppUserPrincipal actor, Pageable pageable) {
        Page<PurchaseRequest> page = actor.roles().contains(Role.ADMIN) || actor.roles().contains(Role.APPROVER)
                ? requests.findAll(pageable) : requests.findAllByRequesterId(actor.id(), pageable);
        return page.map(request -> response(request, decisions.findByRequestId(request.getId()).orElse(null)));
    }
    @Transactional(readOnly = true)
    public RequestResponse get(UUID id, AppUserPrincipal actor) {
        PurchaseRequest request = detailed(id);
        ensureVisible(request, actor);
        return response(request, decisions.findByRequestId(id).orElse(null));
    }
    @Transactional
    public RequestResponse create(RequestDraftInput input, AppUserPrincipal actor) {
        AppUser requester = activeUser(actor.id());
        PurchaseRequest request = new PurchaseRequest(requester, input.title().trim(), input.reason().trim());
        replaceLines(request, input.lines());
        requests.saveAndFlush(request);
        record(requester, request, "CREATED", "Draft request created");
        return response(request, null);
    }
    @Transactional
    public RequestResponse update(UUID id, RequestDraftInput input, AppUserPrincipal actor) {
        PurchaseRequest request = detailed(id); ensureOwner(request, actor); ensureStatus(request, RequestStatus.DRAFT);
        if (input.version() == null || input.version() != request.getVersion()) throw new ConflictException("STALE_REQUEST", "Request changed. Reload it before saving.");
        request.replace(input.title().trim(), input.reason().trim()); replaceLines(request, input.lines());
        try { requests.flush(); } catch (ObjectOptimisticLockingFailureException ex) { throw stale(); }
        record(activeUser(actor.id()), request, "UPDATED", "Draft request updated");
        return response(request, null);
    }
    @Transactional
    public RequestResponse submit(UUID id, Long version, AppUserPrincipal actor) {
        PurchaseRequest request = detailed(id); ensureOwner(request, actor); ensureStatus(request, RequestStatus.DRAFT);
        checkVersion(request, version);
        if (request.getLines().isEmpty()) throw new ConflictException("EMPTY_REQUEST", "A request needs at least one item before submission.");
        request.submit();
        try { requests.flush(); } catch (ObjectOptimisticLockingFailureException ex) { throw stale(); }
        record(activeUser(actor.id()), request, "SUBMITTED", "Request submitted for approval");
        return response(request, null);
    }
    @Transactional
    public RequestResponse decide(UUID id, DecisionInput input, AppUserPrincipal actor) {
        PurchaseRequest request = detailed(id);
        if (!actor.roles().contains(Role.ADMIN) && !actor.roles().contains(Role.APPROVER)) throw new org.springframework.security.access.AccessDeniedException("Approval role required");
        if (request.getRequester().getId().equals(actor.id())) throw new org.springframework.security.access.AccessDeniedException("Separation of duties prevents self-approval");
        ensureStatus(request, RequestStatus.SUBMITTED); checkVersion(request, input.version());
        AppUser approver = activeUser(actor.id());
        request.decide(input.decision());
        ApprovalDecision decision = new ApprovalDecision(request, approver, input.decision(), input.comment() == null || input.comment().isBlank() ? null : input.comment().trim());
        try { decisions.saveAndFlush(decision); requests.flush(); }
        catch (DataIntegrityViolationException | ObjectOptimisticLockingFailureException ex) { throw stale(); }
        record(approver, request, input.decision().name(), input.decision() == Decision.APPROVE ? "Request approved" : "Request rejected");
        return response(request, decision);
    }
    private PurchaseRequest detailed(UUID id) { return requests.findDetailedById(id).orElseThrow(() -> new NotFoundException("REQUEST_NOT_FOUND", "Purchase request was not found.")); }
    private AppUser activeUser(UUID id) { AppUser user = users.findById(id).orElseThrow(() -> new NotFoundException("USER_NOT_FOUND", "User was not found.")); if (!user.isActive()) throw new org.springframework.security.access.AccessDeniedException("Inactive account"); return user; }
    private void replaceLines(PurchaseRequest request, java.util.List<RequestLineInput> inputs) {
        Set<UUID> unique = new HashSet<>();
        for (RequestLineInput input : inputs) {
            if (input.quantity() > 1_000_000 || input.estimatedUnitPriceMinor() > 1_000_000_000_000L) throw new ConflictException("LINE_LIMIT_EXCEEDED", "Requested quantity or estimate is above the allowed limit.");
            if (!unique.add(input.productId())) throw new ConflictException("DUPLICATE_PRODUCT", "Each product may appear only once in a request.");
            Product product = products.findById(input.productId()).filter(Product::isActive).orElseThrow(() -> new NotFoundException("PRODUCT_NOT_FOUND", "An active product was not found."));
            request.addLine(new PurchaseRequestLine(product, input.quantity(), input.estimatedUnitPriceMinor()));
        }
    }
    private void ensureVisible(PurchaseRequest request, AppUserPrincipal actor) { if (!request.getRequester().getId().equals(actor.id()) && !actor.roles().contains(Role.ADMIN) && !actor.roles().contains(Role.APPROVER)) throw new NotFoundException("REQUEST_NOT_FOUND", "Purchase request was not found."); }
    private void ensureOwner(PurchaseRequest request, AppUserPrincipal actor) { if (!request.getRequester().getId().equals(actor.id()) && !actor.roles().contains(Role.ADMIN)) throw new NotFoundException("REQUEST_NOT_FOUND", "Purchase request was not found."); }
    private void ensureStatus(PurchaseRequest request, RequestStatus expected) { if (request.getStatus() != expected) throw new ConflictException("INVALID_REQUEST_STATE", "This action is not allowed in the current request state."); }
    private void checkVersion(PurchaseRequest request, Long version) { if (version == null || version != request.getVersion()) throw stale(); }
    private ConflictException stale() { return new ConflictException("STALE_REQUEST", "Request changed or was already decided. Reload it before trying again."); }
    private void record(AppUser actor, PurchaseRequest request, String action, String summary) { audit.save(new AuditEvent(actor, request.getId(), action, summary)); }
    private RequestResponse response(PurchaseRequest request, ApprovalDecision decision) { return RequestResponse.from(request, decision, audit.findAllByEntityTypeAndEntityIdOrderByCreatedAtAsc("PURCHASE_REQUEST", request.getId())); }
}
