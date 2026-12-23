package com.rashikayadav.procureflow.vendors;

import com.rashikayadav.procureflow.common.ConflictException;
import com.rashikayadav.procureflow.common.NotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;
import java.util.UUID;

@Service
public class VendorService {
    private final VendorRepository vendors;
    public VendorService(VendorRepository vendors) { this.vendors = vendors; }

    @Transactional(readOnly = true)
    public Page<VendorResponse> search(String query, boolean includeInactive, Pageable pageable) {
        String term = query == null || query.isBlank() ? null : query.trim();
        return vendors.search(term, includeInactive, pageable).map(VendorResponse::from);
    }

    @Transactional(readOnly = true)
    public VendorResponse get(UUID id) {
        return vendors.findById(id).map(VendorResponse::from)
                .orElseThrow(() -> new NotFoundException("VENDOR_NOT_FOUND", "Vendor was not found."));
    }

    @Transactional
    public VendorResponse create(VendorCreateRequest request) {
        Vendor vendor = new Vendor(request.name().trim(), clean(request.contactName()), normalizeEmail(request.email()), clean(request.phone()));
        try {
            return VendorResponse.from(vendors.saveAndFlush(vendor));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("VENDOR_EMAIL_ALREADY_EXISTS", "A vendor with that email already exists.");
        }
    }

    @Transactional
    public VendorResponse update(UUID id, VendorUpdateRequest request) {
        Vendor vendor = vendors.findById(id).orElseThrow(() -> new NotFoundException("VENDOR_NOT_FOUND", "Vendor was not found."));
        vendor.update(request.name() == null ? null : request.name().trim(), clean(request.contactName()),
                request.email() == null ? null : normalizeEmail(request.email()), clean(request.phone()), request.active());
        try {
            vendors.flush();
            return VendorResponse.from(vendor);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("VENDOR_EMAIL_ALREADY_EXISTS", "A vendor with that email already exists.");
        }
    }

    private String normalizeEmail(String email) { return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT); }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
