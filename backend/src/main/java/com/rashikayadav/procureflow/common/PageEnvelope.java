package com.rashikayadav.procureflow.common;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageEnvelope<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    public static <T> PageEnvelope<T> from(Page<T> page) {
        return new PageEnvelope<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
