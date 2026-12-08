package com.resolvedesk.identity.config;

import com.resolvedesk.identity.entity.Permission;
import com.resolvedesk.identity.entity.Role;
import com.resolvedesk.identity.repository.PermissionRepository;
import com.resolvedesk.identity.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.springframework.core.annotation.Order;

@Component
@Order(1)
public class RbacDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RbacDataInitializer(
            RoleRepository roleRepository,
            PermissionRepository permissionRepository
    ) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Permission ticketCreate = createPermission(
                "TICKET_CREATE",
                "Create support ticket"
        );

        Permission ticketReply = createPermission(
                "TICKET_REPLY",
                "Reply to support ticket"
        );

        Permission ticketAssign = createPermission(
                "TICKET_ASSIGN",
                "Assign ticket to agent"
        );

        Permission userManage = createPermission(
                "USER_MANAGE",
                "Manage users"
        );

        Permission roleManage = createPermission(
                "ROLE_MANAGE",
                "Manage roles and permissions"
        );

        createRole("CUSTOMER", "Customer", List.of(ticketCreate));

        createRole(
                "AGENT",
                "Support Agent",
                List.of(ticketReply, ticketAssign)
        );

        createRole(
                "ADMIN",
                "Administrator",
                List.of(
                        ticketCreate,
                        ticketReply,
                        ticketAssign,
                        userManage,
                        roleManage
                )
        );
    }

    private Permission createPermission(String code, String description) {
        return permissionRepository.findByCode(code)
                .orElseGet(() -> {
                    Permission permission = new Permission();
                    permission.setCode(code);
                    permission.setDescription(description);
                    return permissionRepository.save(permission);
                });
    }

    private void createRole(
            String code,
            String name,
            List<Permission> permissions
    ) {
        if (roleRepository.findByCode(code).isPresent()) {
            return;
        }

        Role role = new Role();
        role.setCode(code);
        role.setName(name);
        role.setPermissions(new HashSet<>(permissions));

        roleRepository.save(role);
    }
}