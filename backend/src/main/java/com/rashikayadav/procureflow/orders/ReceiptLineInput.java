package com.rashikayadav.procureflow.orders;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;
public record ReceiptLineInput(@NotNull UUID purchaseOrderLineId,@PositiveOrZero long acceptedQuantity,@PositiveOrZero long rejectedQuantity){}
