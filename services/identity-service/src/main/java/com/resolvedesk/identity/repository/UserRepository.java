package com.resolvedesk.identity.repository;

import com.resolvedesk.identity.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByIdAndEnabledTrue(UUID id);

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    long countByRoles_Code(String code);
}