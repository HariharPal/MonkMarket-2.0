package com.monkmarket.identity_service.repository;

import com.monkmarket.identity_service.entity.user.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findByRoleName(String roleName);

    @Query("select ur.role.roleName from UserRole ur where ur.user.userId = :userId")
    List<String> findRoleNamesByUserId(@Param("userId") UUID userId);

}
