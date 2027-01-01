package com.stratech.site.repository;

import com.stratech.site.domain.AdminUser;
import com.stratech.site.domain.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    Optional<AdminUser> findByEmailIgnoreCase(String email);

    List<AdminUser> findAllByOrderByFullNameAsc();

    long countByRoleAndEnabledTrue(Role role);
}
