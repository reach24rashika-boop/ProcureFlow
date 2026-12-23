package com.rashikayadav.procureflow.identity;

import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record UserUpdateRequest(@NotEmpty Set<Role> roles, Boolean active) {}
