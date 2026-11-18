package com.hayder.users.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import com.hayder.users.entities.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByRole(String role);
}

