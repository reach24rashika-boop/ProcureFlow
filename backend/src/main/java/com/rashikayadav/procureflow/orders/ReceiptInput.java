package com.rashikayadav.procureflow.orders;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
public record ReceiptInput(@Size(max=120) String reference,@NotEmpty @Size(max=100) List<@Valid ReceiptLineInput> lines){}
