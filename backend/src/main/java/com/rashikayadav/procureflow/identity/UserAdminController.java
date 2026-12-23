package com.rashikayadav.procureflow.identity;

import com.rashikayadav.procureflow.common.PageEnvelope;
import com.rashikayadav.procureflow.common.Paging;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserAdminController {
    private final AppUserRepository users;
    private final UserDirectoryService directory;
    public UserAdminController(AppUserRepository users, UserDirectoryService directory) { this.users = users; this.directory = directory; }

    @GetMapping
    PageEnvelope<UserResponse> list(@RequestParam(required = false) @Size(max = 100) String q,
                                    @RequestParam(defaultValue = "false") boolean includeInactive,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "20") int size,
                                    @RequestParam(defaultValue = "email") String sort,
                                    @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = Paging.page(page, size, sort, direction, Set.of("email", "createdAt"), "email");
        Page<UserResponse> result = users.search(q == null || q.isBlank() ? null : q.trim(), includeInactive, pageable).map(UserResponse::from);
        return PageEnvelope.from(result);
    }

    @PostMapping
    UserResponse create(@Valid @RequestBody UserCreateRequest request) { return directory.create(request); }

    @PatchMapping("/{id}")
    UserResponse update(@PathVariable UUID id, @Valid @RequestBody UserUpdateRequest request) {
        return directory.update(id, request);
    }
}
