package com.resolvedesk.identity.service;

import com.resolvedesk.identity.dto.UserResponse;
import com.resolvedesk.identity.entity.User;
import com.resolvedesk.identity.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.resolvedesk.identity.dto.UpdateUserRolesRequest;
import com.resolvedesk.identity.entity.Role;
import com.resolvedesk.identity.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.resolvedesk.identity.dto.UpdateUserStatusRequest;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import com.resolvedesk.identity.dto.CreateAgentRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String ADMIN_ROLE = "ADMIN";
    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(this::toResponse);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.isEnabled(),
                user.getRoles().stream()
                        .map(role -> role.getCode())
                        .collect(Collectors.toSet()),
                user.getCreatedAt()
        );
    }

    @Transactional
    public UserResponse createUserByAdmin(
            CreateAgentRequest request
    ) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        Set<Role> roles = request.roleCodes().stream()
                // Chuẩn hoá code trước khi tìm role trong database.
                .map(String::trim)
                .map(String::toUpperCase)
                .map(roleCode -> roleRepository.findByCode(roleCode)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Role not found: " + roleCode
                        )))
                .collect(Collectors.toSet());

        User user = new User();
        user.setEmail(request.email().trim());
        user.setFullName(request.fullName().trim());
        user.setPasswordHash(
                passwordEncoder.encode(request.temporaryPassword())
        );

        // User kế thừa permission thông qua các role được Admin chọn.
        user.getRoles().addAll(roles);

        User savedUser = userRepository.save(user);
        return toResponse(savedUser);
    }
    @Transactional
    public UserResponse updateRoles(
            UUID currentUserId,
            UUID userId,
            UpdateUserRolesRequest request
    ) {
        // Không cho phép Admin tự xoá role ADMIN của chính mình.
        if (currentUserId.equals(userId)
                && !request.roleCodes().contains(ADMIN_ROLE)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot remove ADMIN role from your own account"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        Set<Role> roles = request.roleCodes().stream()
                .map(String::trim)
                .map(String::toUpperCase)
                .map(roleCode -> roleRepository.findByCode(roleCode)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Role not found: " + roleCode
                        )))
                .collect(Collectors.toSet());

        // Thay toàn bộ role cũ bằng danh sách mới do Admin gửi lên.
        user.getRoles().clear();
        user.getRoles().addAll(roles);

        return toResponse(user);
    }

    @Transactional
    public UserResponse updateStatus(
            UUID currentUserId,
            UUID userId,
            UpdateUserStatusRequest request
    ) {
        // Không cho phép Admin tự vô hiệu hoá chính tài khoản của mình.
        if (currentUserId.equals(userId) && !request.enabled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot disable your own account"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        user.setEnabled(request.enabled());
        return toResponse(user);
    }

}
