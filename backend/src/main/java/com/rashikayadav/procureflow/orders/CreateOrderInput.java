package com.rashikayadav.procureflow.orders;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
public record CreateOrderInput(@NotNull UUID requestId,@NotNull UUID vendorId){}
