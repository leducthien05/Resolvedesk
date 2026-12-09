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
    public UserResponse createAgent(
            CreateAgentRequest request
    ) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        Role agentRole = roleRepository.findByCode("AGENT")
                .orElseThrow(() -> new IllegalStateException(
                        "AGENT role is missing. Check RbacDataInitializer."
                ));

        User agent = new User();
        agent.setEmail(request.email().trim());
        agent.setFullName(request.fullName().trim());
        agent.setPasswordHash(
                passwordEncoder.encode(request.temporaryPassword())
        );

        agent.getRoles().add(agentRole);

        User savedAgent = userRepository.save(agent);

        return toResponse(savedAgent);
    }

    @Transactional
    public UserResponse updateRoles(
            UUID currentUserId,
            UUID userId,
            UpdateUserRolesRequest request
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        Set<Role> roles = request.roleCodes().stream()
                .map(roleCode -> roleRepository.findByCode(roleCode)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Unknown role: " + roleCode
                        )))
                .collect(Collectors.toSet());

        boolean targetIsAdmin = hasRole(user, ADMIN_ROLE);

        boolean willRemainAdmin = roles.stream()
                .anyMatch(role -> role.getCode().equals(ADMIN_ROLE));

        if (currentUserId.equals(userId) && targetIsAdmin && !willRemainAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You cannot remove your own ADMIN role"
            );
        }

        if (targetIsAdmin
                && !willRemainAdmin
                && userRepository.countByRoles_Code(ADMIN_ROLE) <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot remove the last ADMIN user"
            );
        }

        user.getRoles().clear();
        user.getRoles().addAll(roles);

        User updatedUser = userRepository.save(user);

        return toResponse(updatedUser);
    }

    @Transactional
    public UserResponse updateStatus(
            UUID currentUserId,
            UUID userId,
            UpdateUserStatusRequest request
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
        boolean targetIsAdmin = hasRole(user, ADMIN_ROLE);

        if (!request.enabled() && currentUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You cannot disable your own account"
            );
        }

        if (!request.enabled()
                && targetIsAdmin
                && userRepository.countByRoles_Code(ADMIN_ROLE) <= 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot disable the last ADMIN user"
            );
        }
        user.setEnabled(request.enabled());

        User updatedUser = userRepository.save(user);

        return toResponse(updatedUser);
    }

    private boolean hasRole(User user, String roleCode) {
        return user.getRoles().stream()
                .anyMatch(role -> role.getCode().equals(roleCode));
    }
}