package com.rashikayadav.procureflow.vendors;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VendorCreateRequest(
        @NotBlank @Size(min = 2, max = 160) String name,
        @Size(max = 120) String contactName,
        @Email @Size(max = 320) String email,
        @Pattern(regexp = "[+0-9() .-]{7,40}") String phone) {}
