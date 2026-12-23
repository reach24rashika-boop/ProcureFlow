package com.rashikayadav.procureflow.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RequestDraftInput(@NotBlank @Size(max = 160) String title,
                                @NotBlank @Size(max = 2000) String reason,
                                @NotEmpty @Size(max = 100) List<@Valid RequestLineInput> lines,
                                @jakarta.validation.constraints.PositiveOrZero Long version) {}
