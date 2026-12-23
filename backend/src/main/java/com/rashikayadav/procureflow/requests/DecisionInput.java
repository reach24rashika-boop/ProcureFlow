package com.rashikayadav.procureflow.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionInput(@NotNull Decision decision, @Size(max = 1000) String comment, @jakarta.validation.constraints.PositiveOrZero Long version) {}
