package com.resolvedesk.identity.controller;

import com.resolvedesk.identity.dto.CurrentUserResponse;
import com.resolvedesk.identity.dto.UserResponse;
import com.resolvedesk.identity.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import com.resolvedesk.identity.dto.UpdateUserRolesRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.resolvedesk.identity.dto.UpdateUserStatusRequest;
import org.springframework.web.bind.annotation.PatchMapping;
import java.util.UUID;
import org.springframework.security.core.Authentication;
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @GetMapping("/me")
    public CurrentUserResponse getCurrentUser(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .toList();

        List<String> permissions = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> !authority.startsWith("ROLE_"))
                .toList();

        return new CurrentUserResponse(
                authentication.getName(),
                roles,
                permissions
        );
    }

    @GetMapping("/admin-check")
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    public String checkAdminPermission() {
        return "You have USER_MANAGE permission.";
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    public Page<UserResponse> getUsers(
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return userService.getUsers(pageable);
    }

    @PutMapping("/{userId}/roles")
    @PreAuthorize("hasAuthority('ROLE_MANAGE')")
    public UserResponse updateRoles(
            Authentication authentication,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRolesRequest request
    ) {
        UUID currentUserId = UUID.fromString(authentication.getName());

        return userService.updateRoles(
                currentUserId,
                userId,
                request
        );
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasAuthority('USER_MANAGE')")
    public UserResponse updateStatus(
            Authentication authentication,
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        UUID currentUserId = UUID.fromString(authentication.getName());

        return userService.updateStatus(
                currentUserId,
                userId,
                request
        );
    }
}