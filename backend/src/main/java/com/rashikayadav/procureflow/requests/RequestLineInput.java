package com.rashikayadav.procureflow.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;

public record RequestLineInput(@NotNull UUID productId, @Positive long quantity, @PositiveOrZero long estimatedUnitPriceMinor) {}
