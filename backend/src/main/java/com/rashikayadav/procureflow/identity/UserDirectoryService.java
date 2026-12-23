package com.rashikayadav.procureflow.identity;

import com.rashikayadav.procureflow.common.ApiException;
import com.rashikayadav.procureflow.common.ConflictException;
import com.rashikayadav.procureflow.common.NotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class UserDirectoryService {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    public UserDirectoryService(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users; this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        String email = normalizeEmail(request.email());
        validatePasswordBytes(request.password());
        if (users.findByEmailIgnoreCase(email).isPresent()) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS", "An account with that email already exists.");
        }
        try {
            return UserResponse.from(users.saveAndFlush(new AppUser(email, passwordEncoder.encode(request.password()), request.roles())));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS", "An account with that email already exists.");
        }
    }

    @Transactional
    public UserResponse createBootstrapAdmin(String email, String password) {
        validatePasswordBytes(password);
        String normalized = normalizeEmail(email);
        return users.findByEmailIgnoreCase(normalized).map(existing -> {
            if (!existing.isActive() || !existing.getRoles().contains(Role.ADMIN)) {
                throw new IllegalStateException("The configured bootstrap email belongs to an inactive or non-administrator account.");
            }
            return UserResponse.from(existing);
        }).orElseGet(() -> UserResponse.from(users.saveAndFlush(
                new AppUser(normalized, passwordEncoder.encode(password), Set.of(Role.ADMIN)))));
    }

    @Transactional
    public UserResponse update(UUID id, UserUpdateRequest request) {
        AppUser user = users.findById(id).orElseThrow(() -> new NotFoundException("USER_NOT_FOUND", "User was not found."));
        boolean active = request.active() == null || request.active();
        boolean removesAdmin = user.isActive() && user.getRoles().contains(Role.ADMIN)
                && (!active || !request.roles().contains(Role.ADMIN));
        if (removesAdmin && users.countActiveWithRole(Role.ADMIN) <= 1) {
            throw new ConflictException("LAST_ADMIN_REQUIRED", "At least one active administrator must remain.");
        }
        user.replaceRoles(request.roles());
        if (request.active() != null) user.setActive(request.active());
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public UserResponse get(UUID id) {
        return users.findById(id).map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("USER_NOT_FOUND", "User was not found."));
    }

    private static void validatePasswordBytes(String password) {
        int bytes = password.getBytes(StandardCharsets.UTF_8).length;
        if (bytes < 12 || bytes > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_LENGTH_INVALID", "Password must be 12 to 72 UTF-8 bytes.");
        }
    }

    public static String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
