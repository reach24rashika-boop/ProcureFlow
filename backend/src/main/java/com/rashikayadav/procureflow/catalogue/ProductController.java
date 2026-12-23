package com.rashikayadav.procureflow.catalogue;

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
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService products;
    public ProductController(ProductService products) { this.products = products; }

    @GetMapping
    PageEnvelope<ProductResponse> list(@RequestParam(required = false) @Size(max = 100) String q,
                                       @RequestParam(defaultValue = "false") boolean includeInactive,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size,
                                       @RequestParam(defaultValue = "name") String sort,
                                       @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = Paging.page(page, size, sort, direction, Set.of("name", "sku", "createdAt"), "name");
        return PageEnvelope.from(products.search(q, includeInactive, pageable));
    }

    @GetMapping("/{id}")
    ProductResponse get(@PathVariable UUID id) { return products.get(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    ProductResponse create(@Valid @RequestBody ProductCreateRequest request) { return products.create(request); }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    ProductResponse update(@PathVariable UUID id, @Valid @RequestBody ProductUpdateRequest request) {
        return products.update(id, request);
    }
}
