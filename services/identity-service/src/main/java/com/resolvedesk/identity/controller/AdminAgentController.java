package com.resolvedesk.identity.controller;

import com.resolvedesk.identity.dto.CreateAgentRequest;
import com.resolvedesk.identity.dto.UserResponse;
import com.resolvedesk.identity.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminAgentController {

    private final UserService userService;

    public AdminAgentController(UserService userService) {
        this.userService = userService;
    }

    // Chỉ quản trị viên có cả quyền quản lý user và RBAC mới tạo được tài khoản nội bộ.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('USER_MANAGE') and hasAuthority('RBAC_MANAGE')")
    public UserResponse createUser(@Valid @RequestBody CreateAgentRequest request) {
        return userService.createUserByAdmin(request);
    }
}
