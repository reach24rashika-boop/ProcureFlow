package com.rashikayadav.procureflow.catalogue;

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
public class ProductService {
    private final ProductRepository products;
    public ProductService(ProductRepository products) { this.products = products; }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String query, boolean includeInactive, Pageable pageable) {
        String term = query == null || query.isBlank() ? null : query.trim();
        return products.search(term, includeInactive, pageable).map(ProductResponse::from);
    }

    @Transactional(readOnly = true)
    public ProductResponse get(UUID id) {
        return products.findById(id).map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("PRODUCT_NOT_FOUND", "Product was not found."));
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {
        Product product = new Product(normalizeSku(request.sku()), request.name().trim(), clean(request.description()),
                normalizeUnit(request.unit()), request.reorderPoint() == null ? 0 : request.reorderPoint());
        try {
            return ProductResponse.from(products.saveAndFlush(product));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("SKU_ALREADY_EXISTS", "A product with that SKU already exists.");
        }
    }

    @Transactional
    public ProductResponse update(UUID id, ProductUpdateRequest request) {
        Product product = products.findById(id)
                .orElseThrow(() -> new NotFoundException("PRODUCT_NOT_FOUND", "Product was not found."));
        product.update(request.sku() == null ? null : normalizeSku(request.sku()),
                request.name() == null ? null : request.name().trim(), clean(request.description()),
                request.unit() == null ? null : normalizeUnit(request.unit()), request.reorderPoint(), request.active());
        try {
            products.flush();
            return ProductResponse.from(product);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("SKU_ALREADY_EXISTS", "A product with that SKU already exists.");
        }
    }

    private String normalizeSku(String value) { return value.trim().toUpperCase(Locale.ROOT); }
    private String normalizeUnit(String value) { return value.trim().toUpperCase(Locale.ROOT); }
    private String clean(String value) { return value == null ? null : value.trim(); }
}
