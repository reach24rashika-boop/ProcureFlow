package com.rashikayadav.procureflow.common;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import java.util.Set;

public final class Paging {
    private Paging() {}
    public static Pageable page(int page, int size, String sort, String direction, Set<String> allowedSorts, String defaultSort) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PAGE", "Page must be non-negative and size must be between 1 and 100.");
        }
        String selectedSort = sort == null || sort.isBlank() ? defaultSort : sort;
        if (!allowedSorts.contains(selectedSort)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SORT", "The requested sort field is not supported.");
        }
        Sort.Direction selectedDirection;
        try {
            selectedDirection = Sort.Direction.fromString(direction == null ? "asc" : direction);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_SORT_DIRECTION", "Sort direction must be asc or desc.");
        }
        return PageRequest.of(page, size, Sort.by(selectedDirection, selectedSort));
    }
}
