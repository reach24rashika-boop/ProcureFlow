package com.rashikayadav.procureflow.identity;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserResponse(UUID id, String email, Set<Role> roles, boolean active, Instant createdAt) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getRoles(), user.isActive(), user.getCreatedAt());
    }
    public static UserResponse from(AppUserPrincipal user) {
        return new UserResponse(user.id(), user.email(), user.roles(), user.active(), null);
    }
}
