package com.rashikayadav.procureflow.catalogue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductCreateRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9._/-]{1,63}") String sku,
        @NotBlank @Size(min = 2, max = 120) String name,
        @Size(max = 1000) String description,
        @NotBlank @Pattern(regexp = "(?i)(each|box|kg|g|liter|m|set)") String unit,
        @PositiveOrZero Long reorderPoint) {}
