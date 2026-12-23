package com.rashikayadav.procureflow.vendors;

import com.rashikayadav.procureflow.common.PageEnvelope;
import com.rashikayadav.procureflow.common.Paging;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendors")
@PreAuthorize("hasAnyRole('ADMIN','BUYER')")
public class VendorController {
    private final VendorService vendors;
    public VendorController(VendorService vendors) { this.vendors = vendors; }

    @GetMapping
    PageEnvelope<VendorResponse> list(@RequestParam(required = false) @Size(max = 100) String q,
                                      @RequestParam(defaultValue = "false") boolean includeInactive,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "20") int size,
                                      @RequestParam(defaultValue = "name") String sort,
                                      @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = Paging.page(page, size, sort, direction, Set.of("name", "createdAt"), "name");
        return PageEnvelope.from(vendors.search(q, includeInactive, pageable));
    }

    @GetMapping("/{id}") VendorResponse get(@PathVariable UUID id) { return vendors.get(id); }

    @PostMapping VendorResponse create(@Valid @RequestBody VendorCreateRequest request) { return vendors.create(request); }

    @PatchMapping("/{id}") VendorResponse update(@PathVariable UUID id, @Valid @RequestBody VendorUpdateRequest request) {
        return vendors.update(id, request);
    }
}
