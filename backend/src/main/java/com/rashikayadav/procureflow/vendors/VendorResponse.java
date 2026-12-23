package com.rashikayadav.procureflow.vendors;

import java.time.Instant;
import java.util.UUID;

public record VendorResponse(UUID id, String name, String contactName, String email, String phone,
                             boolean active, long version, Instant createdAt, Instant updatedAt) {
    public static VendorResponse from(Vendor vendor) {
        return new VendorResponse(vendor.getId(), vendor.getName(), vendor.getContactName(), vendor.getEmail(),
                vendor.getPhone(), vendor.isActive(), vendor.getVersion(), vendor.getCreatedAt(), vendor.getUpdatedAt());
    }
}
