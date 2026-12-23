package com.rashikayadav.procureflow.identity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UserCreateRequest(@NotBlank @Email @Size(max = 320) String email,
                                @NotBlank @Size(min = 12, max = 72) String password,
                                @NotEmpty Set<Role> roles) {}
